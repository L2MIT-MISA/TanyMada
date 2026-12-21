// PERSONNE 3 — Demandes & console agent. Ajoute tes pages ici (une <Route> + un lien dans AreaNav).
import { Routes, Route } from "react-router-dom";
import AreaNav from "../../common/AreaNav";
import RequestsPage from "./RequestsPage";
import AgentPage from "./AgentPage";

export default function P3Routes() {
  return (
    <>
      <AreaNav
        titre="Personne 3 — Demandes & agent"
        liens={[{ to: "/p3", label: "Mes demandes" }, { to: "/p3/agent", label: "Console agent" }]}
      />
      <Routes>
        <Route index element={<RequestsPage />} />
        <Route path="agent" element={<AgentPage />} />
      </Routes>
    </>
  );
}
