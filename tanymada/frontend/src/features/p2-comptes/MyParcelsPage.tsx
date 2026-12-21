// Liste de MES terrains (puis dossier foncier)
import { useFetch } from "../../common/useFetch";
import { Parcel } from "../../common/types";

export default function MyParcelsPage() {
  const { data, error, loading } = useFetch<Parcel[]>("/me/parcels");
  if (loading) return <main>Chargement…</main>;
  if (error) return <main>{error} (connectez-vous d'abord)</main>;
  return (
    <main>
      <h2>Mes terrains</h2>
      <ul>
        {data!.map((p) => (
          <li key={p.id}>{p.id} — {p.commune} — {p.surfaceHa} ha — statut : {p.statut}{p.approximatif && " (position approximative)"}</li>
        ))}
      </ul>
    </main>
  );
}
