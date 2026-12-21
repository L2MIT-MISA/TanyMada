// COMMUN : bandeau du haut + zone de page. A revoire
import { Link, Outlet } from "react-router-dom";

export default function Layout() {
  return (
    <>
      <header className="top">
        <Link to="/">TanyMada — Accueil</Link>
      </header>
      <Outlet />
    </>
  );
}
