import java.io.IOException;
import java.util.logging.FileHandler;
import java.util.logging.Logger;
import java.util.logging.SimpleFormatter;
import java.util.logging.LogManager;

public class ShopLogger {
	private static final Logger logger =
			Logger.getLogger("DieselRepairShop");
	
	static {
		try {
			LogManager manager = LogManager.getLogManager();
			Logger registeredLogger = manager.getLogger("DieselRepairShop");
			FileHandler handler = 
					new FileHandler("repair_shop.log", true);
			
			handler.setFormatter(new SimpleFormatter());
			registeredLogger.addHandler(handler);
			registeredLogger.setUseParentHandlers(false);
			
		} catch (IOException e) {
			System.out.println("Unable to create log file. ");
		}
	}
	
	public static Logger getLogger() {
		return logger;
	}

}
