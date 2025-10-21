package controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import model.HuellaCarbonoService;

@WebServlet("/huella")
public class HuellaServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private final HuellaCarbonoService service = new HuellaCarbonoService();

   
   

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
    	String error="";
        try {
            // Si viene vacío (primera vez que entra por GET), solo mostrar el JSP
            if (request.getParameter("operacion") == null) {
                request.getRequestDispatcher("/WEB-INF/views/huella.jsp").forward(request, response);
                return;
            }

            
            
            String transporte = request.getParameter("transporte");
            String operacion = request.getParameter("operacion");
            double kmDiarios = Double.parseDouble(request.getParameter("km"));
            int dias = Integer.parseInt(request.getParameter("dias"));

            if (kmDiarios <= 0 || dias < 1 || dias > 7) {
                throw new IllegalArgumentException("Datos fuera de rango");
            }

            double kg = service.calcularSemanal(transporte, kmDiarios, dias);
            request.setAttribute("kg", kg);
            request.setAttribute("op", operacion);

            switch (operacion) {
                case "CALC_SEMANAL":
                    break;
                case "CLASIFICAR_IMPACTO":
                    request.setAttribute("impacto", service.clasificarImpacto(kg));
                    break;
                case "PROPONER_COMPENSACION":
                    request.setAttribute("comp", service.proponerCompensacion(kg));
                    break;
                default:
                    throw new IllegalArgumentException("Operación no válida");
            }

        }catch(NumberFormatException e) {
			
			error= "Formato de numero invalido";
			
			request.setAttribute("error", error);
			
		}
        catch(IllegalArgumentException e) {
			
			error=e.getMessage();

			request.setAttribute("error", error);
			
		}
        catch (Exception e) {
            request.setAttribute("error", "Error: " + e.getMessage());
        }
        

        // Siempre terminar mostrando la vista
        request.getRequestDispatcher("/WEB-INF/views/huella.jsp").forward(request, response);
    }
    	protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
    		doGet(request, response);
    }

    		
}
