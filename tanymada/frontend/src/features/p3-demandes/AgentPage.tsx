// Console agent (connexion avec le CIN 199999999999 / tél 0340000099)
import { useEffect, useState } from "react";
import { DemandeFonciere } from "../../common/types";
import { demandesAgent, traiterDemande } from "./api";

export default function AgentPage() {
  const [liste, setListe] = useState<DemandeFonciere[]>([]);
  const [error, setError] = useState("");

  const charger = () => demandesAgent().then(setListe).catch((e) => setError(e.message));
  useEffect(() => { charger(); }, []);

  return (
    <main>
      <h2>Console agent</h2>
      {error && <p>{error}</p>}
      <ul>
        {liste.map((d) => (
          <li key={d.id}>
            {d.id} — {d.type} — {d.parcelId} — {d.etape}{" "}
            <button onClick={() => traiterDemande(d.id, "en_instruction").then(charger)}>Instruire</button>
            <button onClick={() => traiterDemande(d.id, "rejetee", "Pièce illisible").then(charger)}>Rejeter</button>
          </li>
        ))}
      </ul>
    </main>
  );
}
