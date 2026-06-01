import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.util.Scanner;

public class Cliente {
    public static void main(String[] args) {
        try {
            
            //isso vai permitir que seu amigo aponte o cliente para o contêiner do servidor.
            String host = (args.length > 0) ? args[0] : "localhost";

            System.out.println("Tentando conectar ao Servidor RMI em: " + host);
            
            //localiza o registro RMI no host informado
            Registry registry = LocateRegistry.getRegistry(host, 1099);

            //recupera a referência do objeto remoto
            ICalculadora calc = (ICalculadora) registry.lookup("ServicoCalculadora");

            System.out.println("Conexão estabelecida com sucesso!\n");
            
            Scanner scanner = new Scanner(System.in);
            
            System.out.print("Digite o primeiro número: ");
            double n1 = scanner.nextDouble();
            
            System.out.print("Digite o segundo número: ");
            double n2 = scanner.nextDouble();

            System.out.println("\n=== Processando Resultados Remotamente ===");
            System.out.println("Soma: "          + calc.somar(n1, n2));
            System.out.println("Subtração: "     + calc.subtrair(n1, n2));
            System.out.println("Multiplicação: " + calc.multiplicar(n1, n2));
            
            try {
                System.out.println("Divisão: " + calc.dividir(n1, n2));
            } catch (Exception e) {
                System.out.println("Divisão: " + e.getMessage());
            }

            scanner.close();
        } catch (Exception e) {
            System.err.println("Erro no cliente: " + e.getMessage());
            e.printStackTrace();
        }
    }
}