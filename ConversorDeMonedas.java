import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Scanner;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

public class ConversorDeMonedas {

    // API estable V4
    private static final String API_URL = "https://api.exchangerate-api.com/v4/latest/";

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        String[] monedas = {"ARS", "EUR", "USD", "JPY", "PEN", "BRL"};
        String[] nombres = {"Peso Argentino", "Euro", "Dólar", "Yen", "Sol Peruano", "Real Brasileño"};

        while (true) {
            System.out.println("\n--- Conversor de Monedas (Oficial) ---");
            for (int i = 0; i < monedas.length; i++) {
                System.out.println((i + 1) + ". " + nombres[i] + " (" + monedas[i] + ")");
            }
            System.out.println("0. Salir");
            
            try {
                System.out.print("Elija moneda base: ");
                int baseIndex = sc.nextInt();
                if (baseIndex == 0) break;
                
                System.out.print("Elija moneda destino: ");
                int targetIndex = sc.nextInt();
                
                System.out.print("Ingrese monto: ");
                double monto = sc.nextDouble();

                double tasa = obtenerTasa(monedas[baseIndex - 1], monedas[targetIndex - 1]);
                
                if (tasa != -1) {
                    System.out.printf(">>> Resultado: %.2f %s = %.2f %s <<<\n", 
                        monto, monedas[baseIndex - 1], (monto * tasa), monedas[targetIndex - 1]);
                }

            } catch (Exception e) {
                System.out.println("Error: Ingrese datos válidos.");
                sc.nextLine(); // Limpiar buffer
            }
        }
        System.out.println("Programa finalizado.");
        sc.close();
    }

    private static double obtenerTasa(String base, String target) {
        try {
            URL url = new java.net.URI(API_URL + base).toURL();
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.connect();

            if (conn.getResponseCode() != 200) return -1;

            BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
            StringBuilder respuesta = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) respuesta.append(line);
            reader.close();

            JsonObject json = JsonParser.parseString(respuesta.toString()).getAsJsonObject();
            return json.getAsJsonObject("rates").get(target).getAsDouble();

        } catch (Exception e) {
            System.out.println("Error en API: " + e.getMessage());
            return -1;
        }
    }
}