// PERSONNE 2 — Comptes & dossier foncier. Ajoute tes pages ici (une <Route> + un lien dans AreaNav).
import { Routes, Route } from "react-router-dom";
import AreaNav from "../../common/AreaNav";
import LoginPage from "./LoginPage";
import MyParcelsPage from "./MyParcelsPage";

export default function P2Routes() {
  return (
    <>
      <AreaNav
        titre="Personne 2 — Comptes & dossier foncier"
        liens={[{ to: "/p2", label: "Connexion" }, { to: "/p2/mes-terrains", label: "Mes terrains" }]}
      />
      <Routes>
        <Route index element={<LoginPage />} />
        <Route path="mes-terrains" element={<MyParcelsPage />} />
      </Routes>
    </>
  );
}
