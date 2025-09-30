"use client";

import { useEffect, useState } from "react";
import { useRouter } from "next/navigation";
import { Task, User } from "@/interface/AppInterface";
import { CheckCircle, XCircle, Trash2, User as UserIcon, PlusCircle } from "lucide-react";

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
    const token = localStorage.getItem("token");
    if (!rawUser || !token) {
      localStorage.removeItem("currentUser");
      localStorage.removeItem("token");
      router.replace("/login");
      return;
    }
    try {
      setCurrentUser(JSON.parse(rawUser) as User);
    } catch {
      localStorage.removeItem("currentUser");
      localStorage.removeItem("token");
      router.replace("/login");
    }
  }, [router]);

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

  const isAdmin = currentUser?.rol?.toUpperCase() === "ADMIN";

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

      // Recargar desde el endpoint en vez de manipular localmente
      const refreshed = await fetch("http://localhost:8080/tasks", {
        headers: { Authorization: `Bearer ${token}` },
      });
      const data: Task[] = await refreshed.json();
      setTasks(data);

      setTitulo("");
      setDescripcion("");
      setOrden(1);
      setAsignado(0);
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

  if (!currentUser) {
    return <div className="p-6">Cargando...</div>;
  }

  return (
    <div className="min-h-screen bg-gradient-to-b from-purple-50 via-white to-purple-100 p-6 text-gray-900">
      {/* HEADER */}
      <header className="mb-8 flex items-center justify-between">
        <h1 className="text-3xl font-bold text-purple-800">Panel de Tareas</h1>
        <button
          onClick={logout}
          className="bg-red-600 hover:bg-red-700 transition text-white px-4 py-2 rounded-xl"
        >
          Cerrar sesión
        </button>
      </header>

      {/* FORM crear */}
      {isAdmin && (
        <form
          onSubmit={addTask}
          className="mb-8 grid gap-4 md:grid-cols-2 lg:grid-cols-4 bg-white p-6 rounded-xl shadow-md"
        >
          <div>
            <label className="block text-sm font-medium text-gray-700 mb-1">
              Título
            </label>
            <input
              type="text"
              value={titulo}
              onChange={(e) => setTitulo(e.target.value)}
              className="w-full border px-3 py-2 rounded focus:ring-2 focus:ring-purple-400"
            />
          </div>
          <div>
            <label className="block text-sm font-medium text-gray-700 mb-1">
              Descripción
            </label>
            <input
              type="text"
              value={descripcion}
              onChange={(e) => setDescripcion(e.target.value)}
              className="w-full border px-3 py-2 rounded focus:ring-2 focus:ring-purple-400"
            />
          </div>
          <div>
            <label className="block text-sm font-medium text-gray-700 mb-1">
              Orden
            </label>
            <input
              type="number"
              value={orden}
              onChange={(e) => setOrden(Number(e.target.value))}
              className="w-full border px-3 py-2 rounded focus:ring-2 focus:ring-purple-400"
            />
          </div>
          <div>
            <label className="block text-sm font-medium text-gray-700 mb-1">
              Usuario asignado
            </label>
            <input
              type="number"
              value={asignado}
              onChange={(e) => setAsignado(Number(e.target.value))}
              className="w-full border px-3 py-2 rounded focus:ring-2 focus:ring-purple-400"
            />
          </div>
          <div className="md:col-span-2 lg:col-span-4 flex justify-end">
            <button
              type="submit"
              className="flex items-center gap-2 bg-purple-600 hover:bg-purple-700 transition text-white px-6 py-2 rounded-lg shadow"
            >
              <PlusCircle size={18} /> Agregar tarea
            </button>
          </div>
        </form>
      )}

      {/* LISTA */}
      <div className="grid gap-4">
        {tasks.map((t) => (
          <div
            key={t.id}
            className="flex justify-between items-center bg-white p-4 rounded-lg shadow hover:shadow-lg transition"
          >
            <div>
              <h2
                className={`font-semibold ${t.completada ? "line-through text-gray-500" : "text-gray-900"
                  }`}
              >
                {t.titulo}
              </h2>
              <p className="text-sm text-gray-600">{t.descripcion}</p>
              <p className="flex items-center gap-1 text-xs text-gray-500 mt-1">
                <UserIcon size={14} /> Usuario ID: {t.idUsuario}
              </p>
            </div>
            <div className="flex items-center gap-3">
              <button
                onClick={() => toggleDone(t)}
                className={`p-2 rounded-full ${t.completada
                  ? "bg-green-100 text-green-700"
                  : "bg-gray-100 text-gray-600"
                  }`}
              >
                {t.completada ? <CheckCircle size={20} /> : <XCircle size={20} />}
              </button>
              {isAdmin && (
                <>
                  <input
                    type="number"
                    value={t.idUsuario}
                    onChange={(e) => reassign(t, Number(e.target.value))}
                    className="border px-2 py-1 rounded w-20 text-sm"
                  />
                  <button
                    onClick={() => deleteTask(t.id)}
                    className="p-2 rounded-full bg-red-100 text-red-600 hover:bg-red-200"
                  >
                    <Trash2 size={20} />
                  </button>
                </>
              )}
            </div>
          </div>
        ))}
      </div>
    </div>
  );
}
