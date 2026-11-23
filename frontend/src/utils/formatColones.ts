const COLONES_FORMAT = new Intl.NumberFormat('es-CR', { maximumFractionDigits: 0 });

// Up to two decimals: the category fees of CU-11 admit them.
const COLONES_WITH_DECIMALS_FORMAT = new Intl.NumberFormat('es-CR', { maximumFractionDigits: 2 });

export const formatColones = (amount: number): string => `₡${COLONES_FORMAT.format(amount)}`;

export const formatColonesWithDecimals = (amount: number): string =>
  `₡${COLONES_WITH_DECIMALS_FORMAT.format(amount)}`;

export const formatFeeRange = (minFee: number, maxFee: number): string =>
  `${formatColones(minFee)} a ${formatColones(maxFee)}`;
