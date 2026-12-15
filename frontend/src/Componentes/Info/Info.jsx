import React from 'react';
import { Link } from 'react-router-dom';
import './Info.css'; 

const Info = () => {
  return (
    <div className="contenedor-principal"> 
      <div className="caja-info"> 
        <h1>En Top Alfajor reunimos los alfajores de marca más queridos y reconocidos de Argentina.</h1>
        <p>Juntamos en un solo lugar los sabores clásicos y las novedades de tus marcas favoritas.</p>
        <p>Sabemos que hay un alfajor perfecto para cada momento y cada gusto. Por eso armamos un catálogo variado, con las marcas que ya conocés y amás.</p>
         <p style={{ fontSize: '0.85rem', opacity: 0.85 }}>
          Top Alfajor es un proyecto demostrativo, creado con fines de aprendizaje y portfolio. No es un comercio real: no se realizan cobros ni envíos. Las marcas y los nombres de productos pertenecen a sus respectivos dueños.
        </p>
      </div>

      <div className="contenedor-boton"> 
        <Link to="/">
          <button className="back-button">Volver a la lista</button> 
        </Link>
      </div>
    </div>
  );
};

export default Info;