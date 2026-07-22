export interface Movie { id: number; title: string; originalTitle?: string; overview: string; posterPath?: string | null; backdropPath?: string | null; voteAverage: number; voteCount?: number; releaseDate?: string | null; genres: string[]; adult?: boolean; originalLanguage?: string; popularity?: number }
export interface MoviePage { items: Movie[]; page: number; totalPages: number; totalResults: number }
export interface MovieDetails extends Movie { runtime: number; status?: string; tagline?: string; productionCountries: string[]; spokenLanguages: string[]; director?: string; cast: { id: number; name: string; character?: string; profilePath?: string }[]; trailers: { id: string; key: string; name: string; site: string; type: string }[]; similarMovies: Movie[] }
export interface HomeMovies { trending: Movie[]; popular: Movie[]; topRated: Movie[]; upcoming: Movie[]; nowPlaying: Movie[] }
export interface Suggestion { id: number; title: string; posterPath?: string; voteAverage: number; mediaType: string }
export interface Favorite { id: number; movieId: number; title: string; posterPath?: string; voteAverage?: number; releaseDate?: string; createdAt: string }
export interface HistoryEntry { id: number; query: string; searchType: string; searchedAt: string }
