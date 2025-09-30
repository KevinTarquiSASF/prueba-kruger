"use client";

import { useEffect, useState } from "react";
import { useRouter } from "next/navigation";
import { User, Rol, JwtPayload } from "@/interface/AppInterface";
import { jwtDecode } from "jwt-decode";

export default function LoginPage() {
  const router = useRouter();
  const [username, setUsername] = useState("");
  const [password, setPassword] = useState("");
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    const rawUser = localStorage.getItem("currentUser");
    const token = localStorage.getItem("token");
    if (rawUser && token) {
      router.replace("/admin");
    }
  }, [router]);

  const handleLogin = async (e: React.FormEvent) => {
    e.preventDefault();
    setError(null);

    try {
      const res = await fetch("http://localhost:8080/auth/login", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ username, password }),
      });

      if (!res.ok) {
        setError("Credenciales inválidas");
        return;
      }

      const data = await res.json();
      const { token } = data as { token: string };

      // Decodificar JWT
      const decoded = jwtDecode<JwtPayload>(token);

      // Normalizar usuario
      const user: User = {
        id: Number(decoded.sub),
        nombre: decoded.username,
        username: decoded.username,
        password: "", // no la guardamos por seguridad
        rol: decoded.rol === "ADMIN" ? Rol.ADMIN_ROL : Rol.USER_ROL,
      };

      localStorage.setItem("token", token);
      localStorage.setItem("currentUser", JSON.stringify(user));

      router.push("/admin");
    } catch (err) {
      console.error(err);
      setError("Error de conexión con el servidor");
    }
  };

  return (
    <div className="min-h-screen flex items-center justify-center p-4 bg-gradient-to-b from-purple-50 via-white to-purple-100">
      <div className="w-full max-w-md rounded-2xl border border-purple-100 bg-white/90 shadow-xl backdrop-blur-sm">
        <div className="px-8 pt-8 pb-6 text-center">
          <h1 className="text-3xl font-semibold tracking-tight text-purple-800">Iniciar sesión</h1>
          <p className="mt-1 text-sm text-purple-700/70">Accede para gestionar tus tareas</p>
        </div>

        <form onSubmit={handleLogin} className="space-y-5 px-8 pb-8">
          <div className="space-y-2">
            <label htmlFor="username" className="text-sm font-medium text-purple-900/80">
              Usuario
            </label>
            <input
              id="username"
              type="text"
              className="w-full rounded-xl border border-purple-200/70 bg-white px-3 py-2 text-gray-900 placeholder:text-purple-300 shadow-sm outline-none focus:border-purple-500 focus:ring-4 focus:ring-purple-200"
              value={username}
              onChange={(e) => setUsername(e.target.value)}
              placeholder="example123"
              autoComplete="username"
              required
            />
          </div>

          <div className="space-y-2">
            <label htmlFor="password" className="text-sm font-medium text-purple-900/80">
              Contraseña
            </label>
            <input
              id="password"
              type="password"
              className="w-full rounded-xl border border-purple-200/70 bg-white px-3 py-2 text-gray-900 placeholder:text-purple-300 shadow-sm outline-none focus:border-purple-500 focus:ring-4 focus:ring-purple-200"
              value={password}
              onChange={(e) => setPassword(e.target.value)}
              placeholder="********"
              autoComplete="current-password"
              required
            />
          </div>

          {error && (
            <div className="rounded-xl border border-red-200 bg-red-50 px-3 py-2 text-sm text-red-700">
              {error}
            </div>
          )}

          <button
            type="submit"
            className="inline-flex w-full items-center justify-center rounded-xl bg-purple-600 py-2.5 font-semibold text-white shadow-sm transition hover:bg-purple-700 focus:outline-none focus:ring-4 focus:ring-purple-300 cursor-pointer"
          >
            Iniciar sesión
          </button>
        </form>
      </div>
    </div>
  );
}
