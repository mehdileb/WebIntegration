import java.net.*;
import java.util.Scanner;

public class ClientChatUDP {

    static final String ADDR_MULTI = "224.0.0.1";
    static final int PORT = 8686;

    static class Recepteur implements Runnable {
        private MulticastSocket socket;
        private String monPseudo;

        Recepteur(MulticastSocket s, String pseudo) {
            this.socket = s;
            this.monPseudo = pseudo;
        }

        @Override
        public void run() {
            byte[] buf = new byte[1024];
            try {
                while (true) {
                    DatagramPacket p = new DatagramPacket(buf, buf.length);
                    socket.receive(p);
                    String msg = new String(p.getData(), 0, p.getLength());
                    if (!msg.startsWith(monPseudo + " : ")) {
                        System.out.println(msg);
                    }
                }
            } catch (Exception e) {
                System.out.println("[Recepteur arrêté]");
            }
        }
    }

    public static void main(String[] args) throws Exception {
        Scanner sc = new Scanner(System.in);
        System.out.print("Entrez votre pseudo : ");
        String pseudo = sc.nextLine().trim();
        if (pseudo.isEmpty()) pseudo = "Anonyme";

        InetAddress groupe = InetAddress.getByName(ADDR_MULTI);
        MulticastSocket socket = new MulticastSocket(PORT);
        socket.joinGroup(groupe);

        new Thread(new Recepteur(socket, pseudo)).start();

        System.out.println("Connecté. Tapez vos messages :");
        while (sc.hasNextLine()) {
            String texte = sc.nextLine().trim();
            if (texte.isEmpty()) continue;
            String msg = pseudo + " : " + texte;
            byte[] data = msg.getBytes();
            socket.send(new DatagramPacket(data, data.length, groupe, PORT));
            System.out.println("[Vous] " + texte);
        }
    }
