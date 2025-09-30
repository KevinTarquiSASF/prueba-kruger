"use client";

import { useEffect, useState } from "react";
import { useRouter } from "next/navigation";
import { Rol, Task, User } from "@/interface/AppInterface";

export default function AdminPage() {
  const router = useRouter();

  const [currentUser, setCurrentUser] = useState<User | null>(null);
  const [tasks, setTasks] = useState<Task[]>([]);
  const [titulo, setTitulo] = useState("");
  const [descripcion, setDescripcion] = useState("");
  const [orden, setOrden] = useState(1);
  const [asignado, setAsignado] = useState<number>(0);

  const token = typeof window !== "undefined" ? localStorage.getItem("token") : null;

  // ---- Cargar usuario autenticado ----
  useEffect(() => {
    const rawUser = localStorage.getItem("currentUser");
    if (!rawUser || !token) {
      router.replace("/login");
      return;
    }
    try {
      setCurrentUser(JSON.parse(rawUser) as User);
    } catch {
      localStorage.removeItem("currentUser");
      router.replace("/login");
    }
  }, [router, token]);

  // ---- Cargar tareas desde API ----
  useEffect(() => {
    if (!token) return;
    fetch("http://localhost:8080/tasks", {
      headers: {
        Authorization: `Bearer ${token}`,
      },
    })
      .then((res) => {
        if (!res.ok) throw new Error("Error cargando tareas");
        return res.json();
      })
      .then((data: Task[]) => setTasks(data))
      .catch((err) => console.error(err));
  }, [token]);

  const isAdmin = currentUser?.rol === Rol.ADMIN_ROL;

  // ---- Crear tarea ----
  const addTask = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!titulo.trim()) return;

    const nueva = {
      titulo,
      descripcion,
      completada: false,
      orden,
      idUsuario: isAdmin ? asignado : currentUser?.id,
    };

    try {
      const res = await fetch("http://localhost:8080/tasks", {
        method: "POST",
        headers: {
          "Content-Type": "application/json",
          Authorization: `Bearer ${token}`,
        },
        body: JSON.stringify(nueva),
      });
      if (!res.ok) throw new Error("Error al crear tarea");
      const saved = await res.json();
      setTasks((prev) => [...prev, saved]);
      setTitulo("");
      setDescripcion("");
    } catch (err) {
      console.error(err);
    }
  };

  // ---- Eliminar tarea ----
  const deleteTask = async (id: number) => {
    if (!isAdmin) return;
    try {
      const res = await fetch(`http://localhost:8080/tasks/${id}`, {
        method: "DELETE",
        headers: { Authorization: `Bearer ${token}` },
      });
      if (res.ok) setTasks((prev) => prev.filter((t) => t.id !== id));
    } catch (err) {
      console.error(err);
    }
  };

  // ---- Toggle completada ----
  const toggleDone = async (task: Task) => {
    try {
      const res = await fetch(`http://localhost:8080/tasks/${task.id}`, {
        method: "PUT",
        headers: {
          "Content-Type": "application/json",
          Authorization: `Bearer ${token}`,
        },
        body: JSON.stringify({ ...task, completada: !task.completada }),
      });
      if (!res.ok) throw new Error("Error al actualizar tarea");
      const updated = await res.json();
      setTasks((prev) => prev.map((t) => (t.id === updated.id ? updated : t)));
    } catch (err) {
      console.error(err);
    }
  };

  // ---- Reasignar usuario ----
  const reassign = async (task: Task, userId: number) => {
    if (!isAdmin) return;
    try {
      const res = await fetch(`http://localhost:8080/tasks/${task.id}`, {
        method: "PUT",
        headers: {
          "Content-Type": "application/json",
          Authorization: `Bearer ${token}`,
        },
        body: JSON.stringify({ ...task, idUsuario: userId }),
      });
      if (!res.ok) throw new Error("Error al reasignar tarea");
      const updated = await res.json();
      setTasks((prev) => prev.map((t) => (t.id === updated.id ? updated : t)));
    } catch (err) {
      console.error(err);
    }
  };

  const logout = () => {
    localStorage.removeItem("currentUser");
    localStorage.removeItem("token");
    router.push("/login");
  };

  if (!currentUser) return null;

  return (
    <div className="min-h-screen bg-gradient-to-b from-purple-50 via-white to-purple-100 p-6 text-gray-900">
      {/* HEADER */}
      <header className="mb-6 flex items-center justify-between">
        <h1 className="text-3xl font-semibold text-purple-800">Panel de tareas</h1>
        <button onClick={logout} className="bg-red-600 text-white px-4 py-2 rounded-xl">
          Salir
        </button>
      </header>

      {/* FORM crear */}
      {isAdmin && (
        <form onSubmit={addTask} className="mb-6 flex gap-2">
          <input
            type="text"
            placeholder="Título"
            value={titulo}
            onChange={(e) => setTitulo(e.target.value)}
            className="border px-2 py-1 rounded"
          />
          <input
            type="text"
            placeholder="Descripción"
            value={descripcion}
            onChange={(e) => setDescripcion(e.target.value)}
            className="border px-2 py-1 rounded"
          />
          <input
            type="number"
            placeholder="Orden"
            value={orden}
            onChange={(e) => setOrden(Number(e.target.value))}
            className="border px-2 py-1 rounded w-20"
          />
          <input
            type="number"
            placeholder="Usuario ID"
            value={asignado}
            onChange={(e) => setAsignado(Number(e.target.value))}
            className="border px-2 py-1 rounded w-20"
          />
          <button type="submit" className="bg-purple-600 text-white px-4 py-2 rounded">
            Agregar
          </button>
        </form>
      )}

      {/* LISTA */}
      <ul className="space-y-2">
        {tasks.map((t) => (
          <li key={t.id} className="flex justify-between items-center bg-white p-3 rounded shadow">
            <span className={t.completada ? "line-through" : ""}>{t.titulo}</span>
            <div className="flex gap-2">
              <input
                type="checkbox"
                checked={t.completada}
                onChange={() => toggleDone(t)}
              />
              {isAdmin && (
                <>
                  <input
                    type="number"
                    value={t.idUsuario}
                    onChange={(e) => reassign(t, Number(e.target.value))}
                    className="border px-1 w-16"
                  />
                  <button onClick={() => deleteTask(t.id)} className="bg-red-500 text-white px-2 rounded">
                    X
                  </button>
                </>
              )}
            </div>
          </li>
        ))}
      </ul>
    </div>
  );
}
