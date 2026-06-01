import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

public class Servidor {
    public static void main(String[] args) {
        try {
            //cria o RMI Registry na porta padrão 1099
            Registry registry = LocateRegistry.createRegistry(1099);

            //instancia o objeto que executará os cálculos
            ICalculadora calculadora = new CalculadoraImpl();

            //registra o objeto no Registry com um nome identificador
            registry.rebind("ServicoCalculadora", calculadora);

            System.out.println("Servidor RMI da Calculadora pronto e rodando na porta 1099...");
        } catch (Exception e) {
            System.err.println("Erro no servidor: " + e.getMessage());
            e.printStackTrace();
        }
    }
}