// Conseiller agricole "en 30 secondes"
import { useState } from "react";
import { useFetch } from "../../../common/useFetch";

interface Advice 
{ 
    confiance: string; 
    avertissement: string; 
    cultures: { nom: string; score: number }[] 
}

export default function AdvisorPage() 
{
  const [parcelId, setParcelId] = useState("P-001");
  const { data, error } = useFetch<Advice>(`/agriculture/advice?parcelId=${parcelId}`);
  return (
    <main>
      <h2>Conseiller agricole</h2>
      <select value={parcelId} onChange={(e) => setParcelId(e.target.value)}>
        <option>P-001</option><option>P-002</option><option>P-003</option>
      </select>
      {error && <p>{error}</p>}
      {data && (
        <>
          <p>Indice de confiance : {data.confiance}</p>
          <ol>{data.cultures.map((c) => <li key={c.nom}>{c.nom} — {c.score}/100</li>)}</ol>
          <small>{data.avertissement}</small>
        </>
      )}
    </main>
  );
}
