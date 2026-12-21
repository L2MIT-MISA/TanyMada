// PERSONNE 1 — Carte & parcelles. Ajoute tes pages ici (une <Route> par page + un lien dans AreaNav).
import { Routes, Route } from "react-router-dom";
import AreaNav from "../../common/AreaNav";
import MapPage from "./MapPage";

export default function P1Routes() {
  return (
    <>
      <AreaNav titre="Personne 1 — Carte & parcelles" liens={[{ to: "/p1", label: "Carte" }]} />
      <Routes>
        <Route index element={<MapPage />} />
      </Routes>
    </>
  );
}
