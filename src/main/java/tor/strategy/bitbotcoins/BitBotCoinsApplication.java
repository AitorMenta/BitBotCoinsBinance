package tor.strategy.bitbotcoins;

import java.io.IOException;
import java.util.Date;
import java.util.List;
import java.util.Timer;
import java.util.TimerTask;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.core.env.Environment;

import tor.strategy.bitbotcoins.entity.Configuration;
import tor.strategy.bitbotcoins.helper.CalculatorHelper;
import tor.strategy.bitbotcoins.motor.*;
import tor.strategy.bitbotcoins.repository.ConfigurationRepository;
import tor.strategy.bitbotcoins.repository.OrderHistoricRepository;
import tor.strategy.bitbotcoins.repository.OrderRepository;
import tor.strategy.bitbotcoins.repository.TransactionRepository;
import tor.strategy.bitbotcoins.repository.UserRepository;
import tor.strategy.bitbotcoins.thread.CalculationThread;

@SpringBootApplication
public class BitBotCoinsApplication {

	private UserRepository userRepository;
	private ConfigurationRepository configurationRepository;
	private OrderRepository orderRepository;
	private TransactionRepository transactionRepository;
	private OrderHistoricRepository ordersHistoricRepository;

	private Environment env;

	private Logger loggerError;

	@Autowired
	public BitBotCoinsApplication(ConfigurationRepository configurationRepository, OrderRepository orderRepository,
			OrderHistoricRepository ordersHistoricRepository, TransactionRepository transactionRepository,
			Environment env) throws IOException {

		String s = "Bienvenido a\n\n";

		s += "████████╗░█████╗░██████╗░  ░██████╗████████╗██████╗░░█████╗░████████╗███████╗░██████╗░██╗███████╗\n";
		s += "╚══██╔══╝██╔══██╗██╔══██╗  ██╔════╝╚══██╔══╝██╔══██╗██╔══██╗╚══██╔══╝██╔════╝██╔════╝░██║██╔════╝\n";
		s += "░░░██║░░░██║░░██║██████╔╝  ╚█████╗░░░░██║░░░██████╔╝███████║░░░██║░░░█████╗░░██║░░██╗░██║█████╗░░\n";
		s += "░░░██║░░░██║░░██║██╔══██╗  ░╚═══██╗░░░██║░░░██╔══██╗██╔══██║░░░██║░░░██╔══╝░░██║░░╚██╗██║██╔══╝░░\n";
		s += "░░░██║░░░╚█████╔╝██║░░██║  ██████╔╝░░░██║░░░██║░░██║██║░░██║░░░██║░░░███████╗╚██████╔╝██║███████╗\n";
		s += "░░░╚═╝░░░░╚════╝░╚═╝░░╚═╝  ╚═════╝░░░░╚═╝░░░╚═╝░░╚═╝╚═╝░░╚═╝░░░╚═╝░░░╚══════╝░╚═════╝░╚═╝╚══════╝\n";

		System.out.println(s);

		this.configurationRepository = configurationRepository;
		this.orderRepository = orderRepository;
		this.ordersHistoricRepository = ordersHistoricRepository;
		this.transactionRepository = transactionRepository;

		loggerError = CalculatorHelper.getErrorLogger("error");
	
		scheduleTimer5min();

		if (env.getActiveProfiles()[0].equals("pro")) {
			Motor m = new Motor(env.getActiveProfiles()[0]);
		}

	}

	private void scheduleTimer5min() {

		int timeRange = 5;

		Timer timerBot = new Timer();

		TimerTask taskBot = createTaskBot();

		Date d = Date.from(CalculatorHelper.getDate(timeRange).toInstant());

		timerBot.scheduleAtFixedRate(taskBot, d, 60 * 1000);// cada 60 segundos
	}

	private TimerTask createTaskBot() {

		TimerTask taskBot;

		taskBot = new TimerTask() {
			@Override
			public void run() {

				List<Configuration> configurations = configurationRepository.findAllGroupByMarketName();

				for (Configuration configuration : configurations) {

					CalculationThread taskThread = new CalculationThread(configuration, configurationRepository,
							orderRepository, ordersHistoricRepository, transactionRepository, loggerError);

					taskThread.start();
				}

			}
		};

		return taskBot;
	}

	public static void main(String[] args) {
		SpringApplication.run(BitBotCoinsApplication.class, args);

//		SpringApplicationBuilder builder = new SpringApplicationBuilder(BitBotCoinsApplication.class);
//		builder.headless(false);
//		ConfigurableApplicationContext context = builder.run(args);
	}

}
