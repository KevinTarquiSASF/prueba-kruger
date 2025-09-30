export enum Rol {
  ADMIN_ROL = "ADMIN",
  USER_ROL = "USER",
}

export interface User {
  id: number;
  nombre: string;
  username: string;
  password: string;
  rol: Rol;
}

export interface Task {
  id: number;
  titulo: string;
  descripcion: string;
  completada: boolean;
  orden: number;
  idUsuario: number;
}

export interface JwtPayload {
  rol: string;
  username: string;
  sub: string;
  exp: number;
  iat: number;
}