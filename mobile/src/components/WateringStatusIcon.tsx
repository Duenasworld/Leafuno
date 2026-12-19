/**
 * Zeichnet zum Giessstatus ein SVG-Symbol.
 * Die Zeichenbefehle in Path beschreiben Linien, Kurven und Bögen im Koordinatensystem von 24 mal 24 Einheiten.
 */
import Svg, { Circle, Path } from "react-native-svg";
import type { WateringStateReason } from "@/types/WateringStateResult";

/** Draws crisp, consistent status symbols at small sizes on web and mobile. */
const WateringStatusIcon = ({ reason, color, size = 16 }: {
  reason: WateringStateReason;
  color: string;
  size?: number;
}) => (
  <Svg
    width={size}
    height={size}
    viewBox="0 0 24 24"
    fill="none"
    stroke={color}
    strokeWidth={1.8}
    strokeLinecap="round"
    strokeLinejoin="round"
    aria-hidden={true}
  >
    {reason === "OVERDUE" ? (
      <>
        {/* Kreis und Ausrufezeichen kennzeichnen überfällige Pflanzen. */}
        <Circle cx={12} cy={12} r={9} />
        <Path d="M12 7.5v5 M12 16h.01" />
      </>
    ) : reason === "DUE_TODAY" || reason === "DUE_SOON" ? (
      <Path d="M12 3C9 7.3 5.5 11 5.5 15a6.5 6.5 0 0 0 13 0C18.5 11 15 7.3 12 3Z" />
    ) : reason === "NOT_DUE" ? (
      <Path d="m5 12 4.5 4.5L19 7" />
    ) : (
      <>
        {/* Der Kreis umrahmt das Fragezeichen für einen unbekannten Status. */}
        <Circle cx={12} cy={12} r={9} />
        {/* M setzt die Position, a zeichnet einen Bogen, c eine Kurve; M12 17h.01 bildet den Punkt. */}
        <Path d="M9.5 9a2.7 2.7 0 0 1 5.3.8c0 1.8-2.8 2.2-2.8 4.2 M12 17h.01" />
      </>
    )}
  </Svg>
);

export default WateringStatusIcon;