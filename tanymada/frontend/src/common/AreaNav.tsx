// COMMUN : petit menu affiché en haut de l'espace de chaque personne.
import { Link } from "react-router-dom";

interface Props { titre: string; liens: { to: string; label: string }[] }

export default function AreaNav({ titre, liens }: Props) {
  return (
    <nav className="area">
      <strong>{titre}</strong>
      {liens.map((l) => <Link key={l.to} to={l.to}>{l.label}</Link>)}
    </nav>
  );
}
