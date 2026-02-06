import java.net.*;
import java.io.*;

/*
 * DA AVVIARE PER PRIMO
 * Server UDP che
 * -riceve il nome di una canzone mp3
 * -controlla se esiste e la invia al client a blocchi con UDP
 */
public class MusicServerUDP {

    public static void main(String[] args) {
        try {
            //socket UDP sulla porta 6000
            DatagramSocket socket = new DatagramSocket(6000);
            System.out.println("Server UDP avviato...");

            //buffer per ricevere il nome della canzone
            byte[] buffer = new byte[1024];
            DatagramPacket richiesta = new DatagramPacket(buffer, buffer.length);

            //attesa richiesta dal client
            socket.receive(richiesta);

            String nomeCanzone = new String(
                    richiesta.getData(), 0, richiesta.getLength());

            System.out.println("Richiesta canzone: " + nomeCanzone);

            //file mp3 (deve stare nella stessa cartella del server)
            File file = new File(nomeCanzone);

            InetAddress clientAddress = richiesta.getAddress();
            int clientPort = richiesta.getPort();

            if (!file.exists()) {
                //se il file non esiste manda errore
                byte[] errore = "ERRORE: file non trovato".getBytes();
                DatagramPacket pErrore = new DatagramPacket(
                        errore, errore.length, clientAddress, clientPort);
                socket.send(pErrore);
                socket.close();
                return;
            }

            //stream per leggere il file mp3
            FileInputStream fis = new FileInputStream(file);
            byte[] fileBuffer = new byte[1024];
            int bytesLetti;

            //invio del file a blocchi
            while ((bytesLetti = fis.read(fileBuffer)) != -1) {
                DatagramPacket pacchetto = new DatagramPacket(
                        fileBuffer, bytesLetti, clientAddress, clientPort);
                socket.send(pacchetto);
            }

            //pacchetto di fine trasmissione
            byte[] fine = "FINE".getBytes();
            DatagramPacket finePacket = new DatagramPacket(
                    fine, fine.length, clientAddress, clientPort);
            socket.send(finePacket);

            fis.close();
            socket.close();

            System.out.println("Invio completato.");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
