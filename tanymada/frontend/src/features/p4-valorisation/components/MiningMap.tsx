import type { RefObject } from "react";

interface MiningMapProps {
    containerRef: RefObject<HTMLDivElement>;
}

export default function MiningMap({
    containerRef
}: MiningMapProps) {

    return (
        <div
            ref={containerRef}
            className="carte"
        />
    );
}