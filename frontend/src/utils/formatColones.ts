const COLONES_FORMAT = new Intl.NumberFormat('es-CR', { maximumFractionDigits: 0 });

export const formatColones = (amount: number): string => `₡${COLONES_FORMAT.format(amount)}`;

export const formatFeeRange = (minFee: number, maxFee: number): string =>
  `${formatColones(minFee)} a ${formatColones(maxFee)}`;
