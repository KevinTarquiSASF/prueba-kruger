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
  descripcion: String;
  completada: Boolean;
  orden: number;
  idUsuario: number;
}
