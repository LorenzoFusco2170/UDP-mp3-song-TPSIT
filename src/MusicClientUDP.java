import java.net.*;
import java.io.*;
import java.util.Scanner;

/*
 * DA AVVIARE PER SECONDO
 * QUANDO CHIEDE LA CANZONE INSERIRE "test.mp3" ALTRIMENTI DARà ERRORE
 * Client UDP che
 * -invia il nome di una canzone mp3 al server
 * -riceve i pacchetti UDP
 * -ricostruisce il file mp3 ricevuto a pacchetti
 */
public class MusicClientUDP {

    public static void main(String[] args) {
        try {
            DatagramSocket socket = new DatagramSocket();
            InetAddress serverAddress = InetAddress.getByName("localhost");
            int serverPort = 6000;

            Scanner scanner = new Scanner(System.in);

            //nome del file richiesto
            System.out.print("Inserisci nome canzone (es. musica.mp3): ");
            String nomeCanzone = scanner.nextLine();

            byte[] richiesta = nomeCanzone.getBytes();
            DatagramPacket pRichiesta = new DatagramPacket(
                    richiesta, richiesta.length, serverAddress, serverPort);

            //invio richiesta
            socket.send(pRichiesta);

            //file ricevuto
            FileOutputStream fos = new FileOutputStream("ricevuto_" + nomeCanzone);
            byte[] buffer = new byte[1024];

            while (true) {
                DatagramPacket pacchetto = new DatagramPacket(buffer, buffer.length);
                socket.receive(pacchetto);

                String messaggio = new String(
                        pacchetto.getData(), 0, pacchetto.getLength());

                //controllo fine trasmissione
                if (messaggio.equals("FINE")) {
                    break;
                }

                //scrittura dei byte ricevuti
                fos.write(pacchetto.getData(), 0, pacchetto.getLength());
            }

            fos.close();
            socket.close();

            System.out.println("Canzone ricevuta correttamente.");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
