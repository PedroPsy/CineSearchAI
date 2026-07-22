export const yearOf = (date?: string | null) => date?.slice(0, 4) ?? '—'
export const rating = (value?: number) => value ? value.toFixed(1) : '—'
export const runtime = (minutes?: number) => minutes ? `${Math.floor(minutes / 60)}h ${minutes % 60}min` : '—'
