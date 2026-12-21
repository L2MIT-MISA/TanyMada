// Mes demandes + formulaire de dépôt (il faut être connecté via l'espace Personne 2)
import { useEffect, useState } from "react";
import { DemandeFonciere } from "../../common/types";
import { mesDemandes, deposerDemande } from "./api";

export default function RequestsPage() {
  const [liste, setListe] = useState<DemandeFonciere[]>([]);
  const [parcelId, setParcelId] = useState("P-005");
  const [message, setMessage] = useState("");
  const [info, setInfo] = useState("");

  const charger = () => mesDemandes().then(setListe).catch((e) => setInfo(e.message + " (connectez-vous d'abord)"));
  useEffect(() => { charger(); }, []);

  async function envoyer() {
    try { await deposerDemande({ type: "regularisation", parcelId, message }); setInfo("Demande déposée."); charger(); }
    catch (e) { setInfo((e as Error).message); }
  }

  return (
    <main>
      <h2>Mes demandes</h2>

      <ul>{liste.map((d) => <li key={d.id}>{d.id} — {d.type} — {d.parcelId} — {d.etape}{d.motif && ` (${d.motif})`}</li>)}</ul>
      <h3>Nouvelle demande</h3>

      <input value={parcelId} onChange={(e) => setParcelId(e.target.value)} />

      <input value={message} onChange={(e) => setMessage(e.target.value)} placeholder="Message" />

      <button onClick={envoyer}>Déposer</button>

      <p>{info}</p>
      
    </main>
  );
}
