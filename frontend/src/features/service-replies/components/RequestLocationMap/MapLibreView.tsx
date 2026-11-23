import { useEffect, useRef } from 'react';
import {
  AttributionControl,
  Map as MapLibreMap,
  Marker,
  NavigationControl,
  setWorkerUrl,
} from 'maplibre-gl';
import 'maplibre-gl/dist/maplibre-gl.css';
// maplibre-gl 6.x has no CSP build; its worker is an ES module. Vite does not emit it on its own,
// so the default URL (relative to the library chunk) 404s. Import it as an asset instead.
import workerUrl from 'maplibre-gl/dist/maplibre-gl-worker.mjs?url';
import {
  getBoundsSizeKm,
  getCircleRing,
  type MapBounds,
} from '@/utils/provinceMapBounds';
import styles from './RequestLocationMap.module.css';
import { getCantonCenter } from '@/utils/cantonCenters';

const LIGHT_STYLE = 'https://tiles.openfreemap.org/styles/positron';
const DARK_STYLE = 'https://tiles.openfreemap.org/styles/dark';
const LOAD_TIMEOUT_MS = 8000;
const ZONE_SOURCE = 'approximate-zone';
const ZONE_FILL_LAYER = 'approximate-zone-fill';
const ZONE_LINE_LAYER = 'approximate-zone-line';
const MIN_RADIUS_KM = 1.5;
const MAX_RADIUS_KM = 3;
const CANTON_ZOOM = 12.5;
const MIN_ZOOM = 7;
const MAX_ZOOM = 17;

interface Zone {
  lon: number;
  lat: number;
  radiusKm: number;
}

interface MapLibreViewProps {
  provinceName: string;
  cantonName: string;
  provinceBounds: MapBounds;
  onFailure: () => void;
}

setWorkerUrl(workerUrl);

const darkQuery = '(prefers-color-scheme: dark)';

// MapLibre cannot parse var() or color-mix(); resolve the theme color to a plain rgb() string.
const readAccentColor = (): string => {
  const probe = document.createElement('span');
  probe.style.color = 'var(--color-primary)';
  probe.style.display = 'none';
  document.body.appendChild(probe);
  const color = getComputedStyle(probe).color;
  probe.remove();
  if (color.startsWith('rgb')) {
    return color;
  }
  // Modern browsers may return oklch()/color(); a 1px canvas read converts it to rgb().
  const context = document.createElement('canvas').getContext('2d', { willReadFrequently: true });
  if (!context) {
    return color;
  }
  context.fillStyle = color;
  context.fillRect(0, 0, 1, 1);
  const [r, g, b] = context.getImageData(0, 0, 1, 1).data;
  return `rgb(${r}, ${g}, ${b})`;
};

const addZoneLayers = (map: MapLibreMap, zone: Zone) => {
  if (map.getSource(ZONE_SOURCE)) {
    return;
  }
  const accent = readAccentColor();
  map.addSource(ZONE_SOURCE, {
    type: 'geojson',
    data: {
      type: 'Feature',
      properties: {},
      geometry: { type: 'Polygon', coordinates: [getCircleRing(zone.lon, zone.lat, zone.radiusKm)] },
    },
  });
  map.addLayer({
    id: ZONE_FILL_LAYER,
    type: 'fill',
    source: ZONE_SOURCE,
    paint: { 'fill-color': accent, 'fill-opacity': 0.25 },
  });
  map.addLayer({
    id: ZONE_LINE_LAYER,
    type: 'line',
    source: ZONE_SOURCE,
    paint: { 'line-color': accent, 'line-width': 2 },
  });
};

export const MapLibreView = ({
  provinceName,
  cantonName,
  provinceBounds,
  onFailure,
}: MapLibreViewProps) => {
  const containerRef = useRef<HTMLDivElement>(null);
  const mapRef = useRef<MapLibreMap | null>(null);
  const zoneRef = useRef<Zone | null>(null);
  // map.isStyleLoaded() is false while any tile is loading, so track the style ourselves.
  const styleLoadedRef = useRef(false);
  const onFailureRef = useRef(onFailure);
  const canton = getCantonCenter(provinceName, cantonName);

  useEffect(() => {
    onFailureRef.current = onFailure;
  }, [onFailure]);

  // Create the map once; remove it on unmount.
  useEffect(() => {
    const container = containerRef.current;
    if (!container) {
      return;
    }
    const mediaQuery = window.matchMedia(darkQuery);
    let loaded = false;
    let failed = false;
    const fail = () => {
      if (!failed) {
        failed = true;
        onFailureRef.current();
      }
    };

    let map: MapLibreMap;
    try {
      map = new MapLibreMap({
        container,
        style: mediaQuery.matches ? DARK_STYLE : LIGHT_STYLE,
        bounds: [
          [provinceBounds[0], provinceBounds[1]],
          [provinceBounds[2], provinceBounds[3]],
        ],
        fitBoundsOptions: { padding: 20 },
        minZoom: MIN_ZOOM,
        maxZoom: MAX_ZOOM,
        cooperativeGestures: true,
        dragRotate: false,
        pitchWithRotate: false,
        maxPitch: 0,
        attributionControl: false,
      });
    } catch {
      fail();
      return;
    }
    mapRef.current = map;
    map.touchZoomRotate.disableRotation();
    map.keyboard.disableRotation();
    map.addControl(new NavigationControl({ showCompass: false }), 'top-right');
    map.addControl(
      new AttributionControl({ compact: false, customAttribution: '© OpenFreeMap © OpenStreetMap' }),
      'bottom-right',
    );

    // No "idle" (style and tiles loaded) within the limit means the map is not usable.
    const timeout = window.setTimeout(() => {
      if (!loaded) {
        fail();
      }
    }, LOAD_TIMEOUT_MS);

    map.once('idle', () => {
      loaded = true;
      window.clearTimeout(timeout);
    });
    styleLoadedRef.current = false;
    map.on('style.load', () => {
      styleLoadedRef.current = true;
      if (zoneRef.current) {
        addZoneLayers(map, zoneRef.current);
      }
    });
    // Only errors before the first "idle" make the map unusable; later tile errors are transient.
    map.on('error', (event) => {
      if (loaded) {
        console.warn('Map error ignored after load', event.error);
        return;
      }
      fail();
    });

    const onThemeChange = (event: MediaQueryListEvent) => {
      styleLoadedRef.current = false;
      map.setStyle(event.matches ? DARK_STYLE : LIGHT_STYLE);
    };
    mediaQuery.addEventListener('change', onThemeChange);

    return () => {
      window.clearTimeout(timeout);
      mediaQuery.removeEventListener('change', onThemeChange);
      map.remove();
      mapRef.current = null;
    };
  }, [provinceBounds]);

  // Frame the canton (or the province if the lookup fails) and mark the approximate zone.
  useEffect(() => {
    const map = mapRef.current;
    if (!map) {
      return;
    }
    const [minLon, minLat, maxLon, maxLat] = canton ? canton.bounds : provinceBounds;
    const lon = canton ? canton.lon : (minLon + maxLon) / 2;
    const lat = canton ? canton.lat : (minLat + maxLat) / 2;

    if (canton) {
      const radiusKm = Math.min(
        MAX_RADIUS_KM,
        Math.max(MIN_RADIUS_KM, getBoundsSizeKm(canton.bounds) / 10),
      );
      zoneRef.current = { lon, lat, radiusKm };
      if (styleLoadedRef.current) {
        addZoneLayers(map, zoneRef.current);
      }
      map.jumpTo({ center: [lon, lat], zoom: CANTON_ZOOM });
    } else {
      zoneRef.current = null;
      map.fitBounds(
        [
          [minLon, minLat],
          [maxLon, maxLat],
        ],
        { padding: 40, duration: 0 },
      );
    }

    const label = document.createElement('div');
    label.className = styles.zoneLabel;
    label.textContent = 'Zona aproximada';
    const marker = new Marker({ element: label, anchor: 'center' }).setLngLat([lon, lat]).addTo(map);

    return () => {
      marker.remove();
      zoneRef.current = null;
      // The map effect's cleanup runs first on unmount and clears mapRef after map.remove().
      if (mapRef.current !== map) {
        return;
      }
      if (map.getLayer(ZONE_LINE_LAYER)) {
        map.removeLayer(ZONE_LINE_LAYER);
      }
      if (map.getLayer(ZONE_FILL_LAYER)) {
        map.removeLayer(ZONE_FILL_LAYER);
      }
      if (map.getSource(ZONE_SOURCE)) {
        map.removeSource(ZONE_SOURCE);
      }
    };
  }, [canton, provinceBounds]);

  return <div ref={containerRef} className={styles.canvas} />;
};
