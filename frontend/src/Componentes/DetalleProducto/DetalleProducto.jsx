import React, { useState, useEffect } from "react";
import { useParams, Link } from "react-router-dom";
import { useCart } from "../Context/CartContext";
import "./DetalleProducto.css";

const PLACEHOLDER_VACIO =
  "data:image/svg+xml;utf8," +
  encodeURIComponent(
    `<svg xmlns="http://www.w3.org/2000/svg" width="250" height="250" viewBox="0 0 250 250">
      <rect width="250" height="250" fill="#f3e8ff"/>
      <text x="50%" y="50%" dominant-baseline="middle" text-anchor="middle" fill="#6b2da6" font-family="sans-serif" font-size="16">
        Sin imagen
      </text>
    </svg>`
  );

const DetalleProducto = () => {
  const { id } = useParams();
  const { agregarAlCarrito } = useCart();

  const [product, setProduct] = useState(null);
  const [errorMsg, setErrorMsg] = useState(null);
  const [cantidad, setCantidad] = useState(1);
  const [agregadoOk, setAgregadoOk] = useState(false);

  useEffect(() => {
    setProduct(null);
    setErrorMsg(null);
    setCantidad(1);
    setAgregadoOk(false);

    fetch(`http://localhost:8080/api/alfajores/${id}`)
      .then((response) => {
        if (!response.ok) {
          throw new Error(`Error en el servidor: ${response.status}`);
        }
        return response.json();
      })
      .then((data) => {
        setProduct(data);
      })
      .catch((error) => {
        console.error("DetalleProducto: Error al buscar el detalle:", error);
        setErrorMsg(error.message);
      });
  }, [id]);

  if (errorMsg) {
    return (
      <div className="detalle-producto-container" style={{ textAlign: "center", marginTop: "50px" }}>
        <h2>No se pudo cargar el producto</h2>
        <p style={{ color: "red" }}>{errorMsg}</p>
        <Link to="/Productos" className="detalle-volver">
          ← Volver al catálogo
        </Link>
      </div>
    );
  }

  if (!product) {
    return (
      <div className="loading-state">
        <p>Cargando detalles del alfajor...</p>
      </div>
    );
  }

  // Normalizamos precio y stock por si cambian nombres de campos
  const precioUnitario = Number(product.monto ?? product.precio ?? 0);
  const stockDisponible = Number(product.stock ?? 0);
  const sinStock = stockDisponible <= 0;

  const handleAgregar = () => {
    if (sinStock) return;

    const cantidadValida = Math.min(Math.max(Number(cantidad) || 1, 1), stockDisponible);

    // Normalizamos precio dentro del objeto guardado para que el carrito lo lea fácil
    agregarAlCarrito({ ...product, precio: precioUnitario }, cantidadValida);

    setAgregadoOk(true);
    setTimeout(() => setAgregadoOk(false), 1800);
  };

  const marcaNombre = product.marca?.nombre;

  return (
    <div className="detalle-producto-container">
      <Link to="/Productos" className="detalle-volver">
        ← Volver al catálogo
      </Link>

      <div className="detalle-producto-card">
        <div className="detalle-img-box">
          <img
            className="detalle-img"
            src={product.imagen || PLACEHOLDER_VACIO}
            alt={product.nombre}
            onError={(e) => {
              e.currentTarget.onerror = null;
              e.currentTarget.src = PLACEHOLDER_VACIO;
            }}
          />
        </div>

        <div className="detalle-info">
          {marcaNombre && <span className="detalle-marca">{marcaNombre}</span>}
          <h1 className="detalle-name">{product.nombre}</h1>
          <p className="detalle-precio">${precioUnitario.toLocaleString("es-AR")}</p>

          <div className="detalle-datos">
            <div className="detalle-dato">
              <span>Stock disponible</span>
              <span>{sinStock ? "Sin stock" : stockDisponible}</span>
            </div>
            <div className="detalle-dato">
              <span>Tipo</span>
              <span>{product.tipo || "Clásico"}</span>
            </div>
            <div className="detalle-dato">
              <span>Cobertura</span>
              <span>{product.categoria?.cobertura || "No especificada"}</span>
            </div>
            <div className="detalle-dato">
              <span>Relleno</span>
              <span>{product.categoria?.relleno || "No especificado"}</span>
            </div>
            {product.pesoGramos != null && (
              <div className="detalle-dato">
                <span>Peso</span>
                <span>{String(product.pesoGramos).replace(".", ",")} g</span>
              </div>
            )}
          </div>

          {sinStock ? (
            <p className="detalle-sin-stock">Producto sin stock por el momento.</p>
          ) : (
            <div className="detalle-acciones">
              <div className="detalle-cantidad" role="group" aria-label="Cantidad">
                <button
                  type="button"
                  className="detalle-cant-btn"
                  onClick={() => setCantidad((c) => Math.max(c - 1, 1))}
                  disabled={cantidad <= 1}
                  aria-label="Restar una unidad"
                >
                  −
                </button>
                <span className="detalle-cant-valor" aria-live="polite">
                  {cantidad}
                </span>
                <button
                  type="button"
                  className="detalle-cant-btn"
                  onClick={() => setCantidad((c) => Math.min(c + 1, stockDisponible))}
                  disabled={cantidad >= stockDisponible}
                  aria-label="Sumar una unidad"
                >
                  +
                </button>
              </div>

              <button
                type="button"
                className="detalle-btn-agregar"
                onClick={handleAgregar}
              >
                Agregar al carrito
              </button>
            </div>
          )}

          {agregadoOk && (
            <p className="mensaje-agregado">¡Agregado al carrito!</p>
          )}
        </div>
      </div>
    </div>
  );
};

export default DetalleProducto;