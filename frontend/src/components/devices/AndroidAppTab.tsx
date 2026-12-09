import { QRCode, Space, Typography } from "antd";

const { Text, Link, Paragraph } = Typography;

const RELEASES_URL = "https://github.com/ubaniak/scoreboard/releases";

type Props = {
  baseUrl?: string;
};

// QR for the Scoreboard Android app: scanning it with the phone's camera opens
// the app (scoreboard://connect) and points it at this server.
export const AndroidAppTab = ({ baseUrl }: Props) => {
  const serverUrl = baseUrl ? `http://${baseUrl}:8080` : "http://localhost:8080";
  const connectLink = `scoreboard://connect?server=${encodeURIComponent(serverUrl)}`;

  return (
    <Space orientation="vertical" size={16} align="center" style={{ width: "100%" }}>
      <QRCode value={connectLink} size={160} />
      <Space orientation="vertical" size={2} align="center">
        <Text type="secondary">Scan with the phone's camera to connect the Scoreboard app</Text>
        <Text>
          Or type this address in the app: <Text copyable strong>{serverUrl}</Text>
        </Text>
      </Space>
      <Paragraph type="secondary" style={{ maxWidth: 360, textAlign: "center", marginBottom: 0 }}>
        Install the app from <code>scoreboard.apk</code> on the{" "}
        <Link href={RELEASES_URL} target="_blank" rel="noreferrer">
          releases page
        </Link>
        . The phone must be on the same Wi-Fi as this computer.
      </Paragraph>
    </Space>
  );
};
