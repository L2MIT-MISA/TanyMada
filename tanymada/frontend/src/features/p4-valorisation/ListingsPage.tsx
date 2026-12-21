// Annonces vérifiées
import { useFetch } from "../../common/useFetch";
import { Annonce } from "../../common/types";

export default function ListingsPage() {
  const { data, error } = useFetch<Annonce[]>("/listings");
  return (
    <main>
      <h2>Annonces</h2>
      {error && <p>{error}</p>}
      <ul>{data?.map((a) => <li key={a.id}>{a.parcelId} — {a.prixAriary.toLocaleString("fr-FR")} Ar — {a.statut}</li>)}</ul>
    </main>
  );
}
