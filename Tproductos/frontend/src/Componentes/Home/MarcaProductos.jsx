import React, { useEffect, useState } from "react";
import { Link, useParams } from "react-router-dom";
import { useCart } from "../Context/CartContext";
import "../Home/HomeSecciones.css";

const BASE_URL = "http://localhost:8080/api";
const UMBRAL_STOCK_BAJO = 8;

const MarcaProductos = () => {
  // :nombre viene de la URL, por ejemplo /marcas/Cofler
  const { nombre } = useParams();
  const { agregarAlCarrito } = useCart();
  const [alfajores, setAlfajores] = useState([]);
  const [cargando, setCargando] = useState(true);
  const [error, setError] = useState(false);

  useEffect(() => {
    const cargar = async () => {
      setCargando(true);
      setError(false);
      try {
        const res = await fetch(`${BASE_URL}/alfajores`);
        if (!res.ok) throw new Error("Respuesta no válida");
        const data = await res.json();
        const lista = Array.isArray(data) ? data : data.content ?? [];
        setAlfajores(lista);
      } catch (err) {
        console.error("Error cargando alfajores de la marca:", err);
        setError(true);
      } finally {
        setCargando(false);
      }
    };
    cargar();
  }, [nombre]);

  const alfajoresDeMarca = alfajores.filter(
    (alf) =>
      alf.marca?.nombre?.trim().toLowerCase() === nombre.trim().toLowerCase()
  );

  return (
    <section className="home-secciones-wrap">
      <div className="home-bloque">
        <Link to="/" className="home-link-ver-todos">
          ← Volver al inicio
        </Link>

        <div className="home-bloque-header" style={{ marginTop: "16px" }}>
          <div>
            <h1 className="home-titulo">{nombre}</h1>
            {!cargando && !error && (
              <p className="home-subtitulo">
                {alfajoresDeMarca.length}{" "}
                {alfajoresDeMarca.length === 1 ? "alfajor" : "alfajores"}
              </p>
            )}
          </div>
        </div>

        {cargando && <div className="home-vacio">Cargando alfajores...</div>}

        {error && (
          <div className="home-vacio">
            No pudimos cargar los alfajores. Probá de nuevo en unos minutos.
          </div>
        )}

        {!cargando && !error && alfajoresDeMarca.length === 0 && (
          <div className="home-vacio">
            Todavía no hay alfajores cargados para {nombre}.
          </div>
        )}

        {!cargando && !error && alfajoresDeMarca.length > 0 && (
          <div className="home-grid-stock">
            {alfajoresDeMarca.map((item) => {
              const precio = Number(item.precio ?? item.monto ?? 0);
              const stockNum = Number(item.stock ?? 0);

              return (
                <article key={item.id} className="home-card-producto">
                  <div className="home-card-img-box">
                    {stockNum <= 0 ? (
                      <span className="home-badge-stock">Sin stock</span>
                    ) : (
                      stockNum <= UMBRAL_STOCK_BAJO && (
                        <span className="home-badge-stock">
                          ¡Quedan {stockNum}!
                        </span>
                      )
                    )}
                    {item.imagen ? (
                      <img
                        src={item.imagen}
                        alt={item.nombre}
                        className="home-card-img"
                        onError={(e) => {
                          e.currentTarget.style.display = "none";
                        }}
                      />
                    ) : (
                      <span className="home-img-placeholder">Alfajor</span>
                    )}
                  </div>

                  <div className="home-card-body">
                    {/* Marca REAL del producto, no la del filtro */}
                    <span className="home-card-marca">{item.marca?.nombre}</span>
                    <Link
                      to={`/alfajores/${item.id}`}
                      style={{ color: "inherit", textDecoration: "none" }}
                    >
                      <h3 className="home-card-nombre">{item.nombre}</h3>
                    </Link>
                    <p className="home-card-precio">
                      ${precio.toLocaleString("es-AR")}
                    </p>

                    <button
                      type="button"
                      className="home-btn-agregar"
                      disabled={stockNum <= 0}
                      onClick={() => agregarAlCarrito(item, 1)}
                    >
                      {stockNum <= 0 ? "Sin stock" : "Agregar al carrito"}
                    </button>
                  </div>
                </article>
              );
            })}
          </div>
        )}
      </div>
    </section>
  );
};

export default MarcaProductos;
