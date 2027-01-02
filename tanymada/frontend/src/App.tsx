// ⚠️ FICHIER COMMUN — déjà branché, PERSONNE ne le modifie.
// Chaque personne gère ses sous-pages dans le index.tsx de SON dossier.
import { Routes, Route } from "react-router-dom";
import Layout from "./common/Layout";
import HomePage from "./common/HomePage";
import P1Routes from "./features/p1-carte";
import P2Routes from "./features/p2-comptes";
import P3Routes from "./features/p3-demandes";
import P4Routes from "./features/p4-valorisation";
import P5Routes from "./features/p5-agriculture";


export default function App() {
  return (
    <Routes>
      <Route element={<Layout />}>
        <Route path="/" element={<HomePage />} />
        <Route path="/p1/*" element={<P1Routes />} />
        <Route path="/p2/*" element={<P2Routes />} />
        <Route path="/p3/*" element={<P3Routes />} />
        <Route path="/p4/*" element={<P4Routes />} />
        <Route path="/p5/*" element={<P5Routes />} />

      </Route>
    </Routes>
  );
}
