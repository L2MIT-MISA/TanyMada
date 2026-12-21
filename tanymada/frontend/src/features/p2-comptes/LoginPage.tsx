// Connexion CIN + téléphone + code OTP (démo : 123456)
import { useState } from "react";
import { useNavigate } from "react-router-dom";
import { demanderCode, verifierCode } from "./api";
import { setToken } from "../../common/auth";

export default function LoginPage() {
  const [cin, setCin] = useState("101111111111");
  const [tel, setTel] = useState("0340000001");
  const [code, setCode] = useState("");
  const [etape, setEtape] = useState<"infos" | "code">("infos");
  const [msg, setMsg] = useState("");
  const navigate = useNavigate();

  async function envoyer() {
    try { setMsg((await demanderCode(cin, tel)).message); setEtape("code"); }
    catch (e) { setMsg((e as Error).message); }
  }
  async function valider() {
    try { setToken((await verifierCode(cin, code)).token); navigate("/p2/mes-terrains"); }
    catch (e) { setMsg((e as Error).message); }
  }

  return (
    <main>
      <h2>Connexion</h2>
      <input value={cin} onChange={(e) => setCin(e.target.value)} placeholder="CIN" />
      <input value={tel} onChange={(e) => setTel(e.target.value)} placeholder="Téléphone" />
      {etape === "infos" ? (
        <button onClick={envoyer}>Recevoir le code</button>
      ) : (
        <>
          <input value={code} onChange={(e) => setCode(e.target.value)} placeholder="Code OTP" />
          <button onClick={valider}>Valider</button>
        </>
      )}
      <p>{msg}</p>
    </main>
  );
}
