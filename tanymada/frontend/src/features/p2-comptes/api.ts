import { api } from "../../common/http";

export const demanderCode = (cin: string, telephone: string) =>
  api<{ message: string }>("/auth/otp", { method: "POST", body: JSON.stringify({ cin, telephone }) });

export const verifierCode = (cin: string, code: string) =>
  api<{ token: string; nom: string; role: string }>("/auth/verify", { method: "POST", body: JSON.stringify({ cin, code }) });
