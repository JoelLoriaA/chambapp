// [minLon, minLat, maxLon, maxLat]
export type MapBounds = readonly [number, number, number, number];

export const PROVINCE_MAP_BOUNDS: Record<string, MapBounds> = {
  'San José': [-84.5, 9.05, -83.55, 10.05],
  Alajuela: [-85.0, 9.85, -84.0, 11.1],
  Cartago: [-84.1, 9.5, -83.3, 10.05],
  Heredia: [-84.25, 9.95, -83.8, 10.8],
  Guanacaste: [-86.0, 9.8, -84.75, 11.25],
  Puntarenas: [-85.3, 8.0, -82.55, 10.3],
  Limón: [-83.95, 9.0, -82.55, 10.95],
};

export const normalizeName = (value: string): string =>
  value.normalize('NFD').replace(/\p{M}/gu, '').toLowerCase().trim();

const NORMALIZED_BOUNDS = new Map<string, MapBounds>(
  Object.entries(PROVINCE_MAP_BOUNDS).map(([name, bounds]) => [normalizeName(name), bounds]),
);

export const getProvinceMapBounds = (provinceName: string): MapBounds | undefined =>
  NORMALIZED_BOUNDS.get(normalizeName(provinceName));

const KM_PER_DEGREE = 111.32;

// Approximate width/height of a bounding box in kilometers.
export const getBoundsSizeKm = ([minLon, minLat, maxLon, maxLat]: MapBounds): number => {
  const midLatRad = (((minLat + maxLat) / 2) * Math.PI) / 180;
  const heightKm = (maxLat - minLat) * KM_PER_DEGREE;
  const widthKm = (maxLon - minLon) * KM_PER_DEGREE * Math.cos(midLatRad);
  return Math.max(heightKm, widthKm);
};

// Closed [lon, lat] ring approximating a circle (equirectangular, fine at city scale).
export const getCircleRing = (
  lon: number,
  lat: number,
  radiusKm: number,
  steps = 64,
): [number, number][] => {
  const latRad = (lat * Math.PI) / 180;
  const ring: [number, number][] = [];
  for (let i = 0; i < steps; i += 1) {
    const angle = (2 * Math.PI * i) / steps;
    ring.push([
      lon + (radiusKm * Math.cos(angle)) / (KM_PER_DEGREE * Math.cos(latRad)),
      lat + (radiusKm * Math.sin(angle)) / KM_PER_DEGREE,
    ]);
  }
  ring.push(ring[0]);
  return ring;
};
