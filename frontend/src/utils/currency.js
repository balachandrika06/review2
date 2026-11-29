// Approximate mid-market USD/INR rate checked on 29 Oct 2026 (XE).
export const USD_TO_INR = 95.22;

const inrFormatter = new Intl.NumberFormat("en-IN", {
  style: "currency",
  currency: "INR",
  minimumFractionDigits: 2,
  maximumFractionDigits: 2,
});

export function formatUSDAsINR(amount) {
  return inrFormatter.format((Number(amount) || 0) * USD_TO_INR);
}

export function convertINRToUSD(amount) {
  return (Number(amount) || 0) / USD_TO_INR;
}
