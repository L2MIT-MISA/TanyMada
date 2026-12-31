// PERSONNE 4 — Agriculture, mines & annonces. Ajoute tes pages ici (une <Route> + un lien dans AreaNav).
import { Routes, Route } from "react-router-dom";
import AreaNav from "../../common/AreaNav";

import AdvisorPage from "./pages/AdvisorPage";
import MiningPage from "./pages/MiningPage";
import ListingsPage from "./pages/ListingsPage";

export default function P4Routes() {
  return (
    <>
      <AreaNav
        titre="Personne 4 — Agriculture, mines & annonces"
        liens={[
          { to: "/p4", label: "Conseiller agricole" },
          { to: "/p4/mines", label: "Information Minières" },
          { to: "/p4/annonces", label: "Annonces" },
        ]}
      />

       {/* Sous routes: default */}
      <Routes>
        <Route index element={<AdvisorPage />} />
        <Route path="mines" element={<MiningPage />} />
        <Route path="annonces" element={<ListingsPage />} />
      </Routes>


    </>
  );
}
