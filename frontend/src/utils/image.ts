const TMDB_IMAGE = 'https://image.tmdb.org/t/p/'
export const movieImage = (path?: string | null, size = 'w500') => path ? `${TMDB_IMAGE}${size}${path}` : 'https://placehold.co/500x750/1f1f1f/b3b3b3?text=CineSearch+AI'
