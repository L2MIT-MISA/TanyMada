// PERSONNE 4 — Agriculture, mines & annonces. Ajoute tes pages ici (une <Route> + un lien dans AreaNav).
import { Routes, Route } from "react-router-dom";
import AreaNav from "../../common/AreaNav";
import AdvisorPage from "./AdvisorPage";
import MiningPage from "./MiningPage";
import ListingsPage from "./ListingsPage";

export default function P4Routes() {
  return (
    <>
      <AreaNav
        titre="Personne 4 — Agriculture, mines & annonces"
        liens={[
          { to: "/p4", label: "Conseiller agricole" },
          { to: "/p4/mines", label: "Mines" },
          { to: "/p4/annonces", label: "Annonces" },
        ]}
      />
      <Routes>
        <Route index element={<AdvisorPage />} />
        <Route path="mines" element={<MiningPage />} />
        <Route path="annonces" element={<ListingsPage />} />
      </Routes>
    </>
  );
}
