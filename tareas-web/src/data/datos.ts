import { Rol, Task, User } from "@/interface/AppInterface";

export const usuariosData: User[] = [
  { id: 1, nombre: "Admin", username: "admin", password: "admin123", rol: Rol.ADMIN_ROL },
  { id: 2, nombre: "Usuario 1", username: "user1", password: "user123", rol: Rol.USER_ROL },
  { id: 3, nombre: "Usuario 2", username: "user2", password: "user123", rol: Rol.USER_ROL },
];

export const tareasIniciales: Task[] = [
];
