package controller.ptContract;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import controller.Controller;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public class CreatePtContractController implements Controller {
	private static final Logger log = LoggerFactory.getLogger(CreatePtContractController.class);

	@Override
	public String execute(HttpServletRequest request, HttpServletResponse response) throws Exception {
		if (request.getMethod().equals("GET")) {
			return "/ptContract/ptContractForm.jsp";
		}
		
		return "/ptContract/ptContractForm.jsp";
	}
	
	
}
