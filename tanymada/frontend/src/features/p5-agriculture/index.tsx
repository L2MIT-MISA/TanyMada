import { Routes, Route, Navigate } from "react-router-dom";
import AreaNav from "../../common/AreaNav";
import AgriculturePage from "./pages/AgriculturePage";

export default function P5Routes() {
    return (
        <>
            <AreaNav
                titre="Personne 5 — Agriculture"
                liens={[
                    { to: "/p5", label: "Recommandations" },
                ]}
            />
            <Routes>
                <Route path="/" element={<AgriculturePage />} />
                <Route path="*" element={<Navigate to="/" />} />
            </Routes>
        </>
    );
}