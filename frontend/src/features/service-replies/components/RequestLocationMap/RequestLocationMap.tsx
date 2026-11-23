import { lazy, Suspense, useEffect, useState } from 'react';
import { Badge } from '@/components/Badge/Badge';
import { getCantonCenter } from '@/utils/cantonCenters';
import { getProvinceMapBounds } from '@/utils/provinceMapBounds';
import styles from './RequestLocationMap.module.css';

interface RequestLocationMapProps {
  provinceName: string;
  cantonName: string;
}

// If the lazy chunk itself cannot be fetched, behave like any other map failure.
const ChunkFailure = ({ onFailure }: { onFailure: () => void }) => {
  useEffect(() => {
    onFailure();
  }, [onFailure]);
  return null;
};

const MapLibreView = lazy(() =>
  import('./MapLibreView')
    .then((m) => ({ default: m.MapLibreView }))
    .catch(() => ({ default: ChunkFailure as never })),
);

const hasWebGL = (): boolean => {
  try {
    const canvas = document.createElement('canvas');
    const gl = canvas.getContext('webgl2') ?? canvas.getContext('webgl');
    gl?.getExtension('WEBGL_lose_context')?.loseContext();
    return gl !== null;
  } catch {
    return false;
  }
};

export const RequestLocationMap = ({ provinceName, cantonName }: RequestLocationMapProps) => {
  const bounds = getProvinceMapBounds(provinceName);
  const [useFallback, setUseFallback] = useState(() => !hasWebGL());

  if (!bounds) {
    return (
      <p className={styles.caption}>
        <span className="muted">
          Ubicación aproximada: {provinceName}, {cantonName}
        </span>
      </p>
    );
  }

  const canton = getCantonCenter(provinceName, cantonName);
  const [minLon, minLat, maxLon, maxLat] = bounds;
  const largerMapUrl = canton
    ? `https://www.openstreetmap.org/#map=12/${canton.lat.toFixed(4)}/${canton.lon.toFixed(4)}`
    : `https://www.openstreetmap.org/#map=9/${((minLat + maxLat) / 2).toFixed(4)}/${((minLon + maxLon) / 2).toFixed(4)}`;
  const embedUrl = `https://www.openstreetmap.org/export/embed.html?bbox=${bounds.join(',')}&layer=mapnik`;

  return (
    <div className={styles.wrapper}>
      <div className={styles.header}>
        <span className={styles.title}>Zona de la solicitud</span>
        <Badge tone="info">Beta</Badge>
      </div>
      <div
        className={styles.map}
        role="region"
        aria-label={`Mapa de la zona aproximada de ${cantonName}, ${provinceName}`}
      >
        {useFallback ? (
          <iframe
            className={styles.fallback}
            src={embedUrl}
            title={`Mapa de la provincia de ${provinceName}`}
            loading="lazy"
          />
        ) : (
          <Suspense fallback={<div className={styles.placeholder} />}>
            <MapLibreView
              provinceName={provinceName}
              cantonName={cantonName}
              provinceBounds={bounds}
              onFailure={() => setUseFallback(true)}
            />
          </Suspense>
        )}
      </div>
      <p className={styles.caption}>
        <span className="muted">
          Vista referencial de la zona del cantón. No muestra la dirección exacta.
        </span>
        <a href={largerMapUrl} target="_blank" rel="noopener noreferrer">
          Ver mapa más grande
        </a>
      </p>
    </div>
  );
};
