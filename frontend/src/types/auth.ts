export interface User { id: number; name: string; email: string }
export interface LoginResponse { accessToken: string; type: string; expiresIn: number; user: User }
export interface LoginInput { email: string; password: string }
export interface RegisterInput extends LoginInput { name: string }
