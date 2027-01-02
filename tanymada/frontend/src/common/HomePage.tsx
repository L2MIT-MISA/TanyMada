// COMMUN : page d'accueil = 4 cartes, une par personne. Clic = on entre dans son espace.
import { Link } from "react-router-dom";

const ESPACES = [
  { to: "/p1", couleur: "#16a34a", personne: "Personne 1", titre: "Carte & parcelles",
    desc: "Carte interactive, couches, statut des terrains.", dossier: "features/p1-carte" },
  { to: "/p2", couleur: "#2563eb", personne: "Personne 2", titre: "Comptes & dossier foncier",
    desc: "Connexion CIN + OTP, mes terrains, dossier.", dossier: "features/p2-comptes" },
  { to: "/p3", couleur: "#d97706", personne: "Personne 3", titre: "Demandes & console agent",
    desc: "Régularisation, dépôt de demandes, traitement par l'agent.", dossier: "features/p3-demandes" },
  { to: "/p4", couleur: "#9333ea", personne: "Personne 4", titre: "Agriculture, mines & annonces",
    desc: "Conseiller agricole, indices miniers, annonces.", dossier: "features/p4-valorisation" },
  { to: "/p5", couleur: "#0891b2", personne: "Personne 5", titre: "Recommandations agricoles",
    desc: "Suggestions de plantation selon le terrain (climat, sol, relief).", dossier: "features/p5-agriculture" },
];

export default function HomePage() 
{
  return (
    <main>
      <h1>TanyMada — Plateforme foncière, agricole et minière</h1>
      <p>Choisis ta carte pour ouvrir ton espace de travail.</p>
      <div className="cartes">
        {ESPACES.map((e) => (
          <Link key={e.to} to={e.to} className="carte-perso" style={{ borderColor: e.couleur }}>
            <span className="badge" style={{ background: e.couleur }}>{e.personne}</span>
            <h3>{e.titre}</h3>
            <p>{e.desc}</p>
            <small>Dossier : {e.dossier}</small>
            <span className="ouvrir" style={{ color: e.couleur }}>Ouvrir mon espace →</span>
          </Link>
        ))}
      </div>
    </main>
  );
}
