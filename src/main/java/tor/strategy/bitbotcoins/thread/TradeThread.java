package tor.strategy.bitbotcoins.thread;

import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.io.UnsupportedEncodingException;
import java.net.MalformedURLException;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import javax.mail.MessagingException;

import org.apache.log4j.Logger;
import org.json.JSONObject;
import org.springframework.web.client.RestClientException;
import tor.strategy.bitbotcoins.api.BinanceDtoMapper;
import tor.strategy.bitbotcoins.api.BinanceSignedClient;

import tor.strategy.bitbotcoins.api.BinanceSymbolUtil;
import tor.strategy.bitbotcoins.api.BittrexApi_BinancePort;
import tor.strategy.bitbotcoins.bean.Balance;
import tor.strategy.bitbotcoins.bean.Calculations;
import tor.strategy.bitbotcoins.bean.MarketSummaryBean;
import tor.strategy.bitbotcoins.bean.OrderBean;
import tor.strategy.bitbotcoins.bean.Uuid;
import tor.strategy.bitbotcoins.bean.UuidResponse;
import tor.strategy.bitbotcoins.entity.Configuration;
import tor.strategy.bitbotcoins.entity.Order;
import tor.strategy.bitbotcoins.entity.OrderHistoric;
import tor.strategy.bitbotcoins.entity.Transaction;
import tor.strategy.bitbotcoins.helper.AppConstants;
import tor.strategy.bitbotcoins.helper.ExchangePrecisionUtil;
import tor.strategy.bitbotcoins.helper.Help;
import tor.strategy.bitbotcoins.helper.StrategyHelper;
import tor.strategy.bitbotcoins.helper.TradeHelper;
import tor.strategy.bitbotcoins.indicators.Macd;
import tor.strategy.bitbotcoins.indicators.Rsi;
import tor.strategy.bitbotcoins.indicators.Williams;
import tor.strategy.bitbotcoins.repository.ConfigurationRepository;
import tor.strategy.bitbotcoins.repository.OrderHistoricRepository;
import tor.strategy.bitbotcoins.repository.OrderRepository;
import tor.strategy.bitbotcoins.repository.TransactionRepository;

public class TradeThread extends Thread {

    private Logger loggerError;

    private ConfigurationRepository configurationRepository;
    private OrderRepository orderRepository;
    private TransactionRepository transactionRepository;
    private OrderHistoricRepository orderHistoricRepository;

    private Configuration configuration;
    private Calculations calculations;

    private boolean isToSell = true;
    private boolean isToBuy = true;
    boolean nowIsAfterThanOrderUpdate;
    private final BittrexApi_BinancePort port;

    public TradeThread(Calculations calculations, Configuration configuration,
            ConfigurationRepository configurationRepository, OrderRepository orderRepository,
            OrderHistoricRepository orderHistoricRepository, TransactionRepository transactionRepository,
            Logger loggerError) {

        this.configurationRepository = configurationRepository;
        this.orderRepository = orderRepository;
        this.orderHistoricRepository = orderHistoricRepository;
        this.transactionRepository = transactionRepository;

        this.configuration = configuration;
        this.calculations = calculations;

        this.loggerError = loggerError;
        this.port = BittrexApi_BinancePort.fromConfiguration(configuration);

    }

    @Override
    public void run() {

        long time = System.currentTimeMillis();
        String print = "";
        String origClientOrderId = configuration.getUser().getName();
        try {

            for (MarketSummaryBean marketSummaryBean : calculations.getMarketSummaryBeans()) {

                Rsi rsi = new Rsi(marketSummaryBean.getRsi(), configuration);
                Williams williams = new Williams(marketSummaryBean.getWilliams(), configuration);
                Macd macd = new Macd(marketSummaryBean.getMacd(), marketSummaryBean.get_signal(), configuration);

                switch (marketSummaryBean.getTimeRange()) {

                    case 5:

                        isToSell = (isToSell && StrategyHelper.isToSell(rsi, williams, macd));
                        isToBuy = (isToBuy && StrategyHelper.isToBuy(rsi, williams, macd));

                        // print += "Time 05 isToSell: " + isToSell + " isToBuy:" + isToBuy + "\n";
                        break;

                    case 60:

                        isToSell = (isToSell && StrategyHelper.isToSell(rsi, williams, macd)
                                && StrategyHelper.isMasToSell(marketSummaryBean));
                        isToBuy = (isToBuy && StrategyHelper.isToBuy(rsi, williams, macd)
                                && StrategyHelper.isMasToBuy(marketSummaryBean));

                        // print += "Time 60 isToSell: " + isToSell + " isToBuy:" + isToBuy + "\n";
                        break;

//				case 24:
//
//					isToSell = (isToSell && StrategyHelper.isMacdToSell(macd));
//					isToBuy = (isToBuy && StrategyHelper.isMacdToBuy(macd));
                }

            }

            double last = calculations.getMarketSummaryBeans().get(0).getLast();

            List<Order> ordersList = this.configuration.getOrders();

            for (int i = 0; i < ordersList.size(); i++) {

                Order o = ordersList.get(i);

                OrderBean orderBean;

                if (ordersList.size() - 1 == i) {

                    orderBean = getOrderById(o);
                } else {

                    orderBean = o.getOrderBean();
                }

                if (StrategyHelper.isBuyAndOpen(o.getDirection(), o.getStatus())
                        || StrategyHelper.isSellAndOpen(o.getDirection(), o.getStatus())) {
                    updateOrderByOrderBean(orderBean, o.getFather(), o);
                }

                if (orderBean != null) {

                    updateOrderByOrderBean(o, orderBean);

                    nowIsAfterThanOrderUpdate = TradeHelper.nowIsAfterThanOrderUpdate(orderBean.getUpdatedAt(),
                            this.configuration.getTimeRange());

                    isBuyAndClose(o, last);

                    isBuyAndOpen(o, origClientOrderId);

                    isSellAndOpen(o);

                    isSellAndClose(o);

                }
            }

            if (!this.configuration.isStopBuy()) {

                isToBuy(isToBuy, ordersList, last, this.configuration.getTimeRange(),
                        this.configuration.getMarket().getMarketName(), this.configuration.getMarginOrder(),
                        this.configuration.getMaxNumOrders(), this.configuration.getMarginAfterSellOrder());
            }

            for (Order order : ordersList) {

                if (order.isToSell()) {

                    if (StrategyHelper.isBuyAndOpen(order.getDirection(), order.getStatus())) {

                        cancelBuy(order, origClientOrderId);

                    } else if (StrategyHelper.isSellAndOpen(order.getDirection(), order.getStatus())) {

                        cancelSell(order);

                    } else if (StrategyHelper.isBuyAndClose(order.getDirection(), order.getStatus())) {

                        double ganancias = TradeHelper.getSellGain(TradeHelper.getTotalToSellNet(order, last), order);

                        if (!configuration.isDemo()) {

                            sendSell(order, last, ganancias);

                        } else {

                            OrderBean orderSellBean = TradeHelper.createSellLimit_DEMO(order, last,
                                    configuration.getMarket().getMarketName(), configuration.getTimeRange());

                            saveOrderWhenSell(orderSellBean, order);

                            TradeHelper.preparePreSellPrint(orderSellBean.getId(), ganancias,
                                    configuration.getMarket().getBaseCurrency());

                        }
                    }
                }
            }

            print += "**** LAST " + Help.getDoubleValueFormatted(last) + " "
                    + this.configuration.getMarket().getMarketName() + " Size : " + ordersList.size();

        } catch (Exception e) {

            StringWriter sw = new StringWriter();
            e.printStackTrace(new PrintWriter(sw));
            String errmsg = sw.toString();

            try {
                Help.sendEmail(AppConstants.EMAIL_ADMIN, "Error en " + this.configuration.getMarket().getMarketName(),
                        errmsg);
            } catch (MessagingException e1) {
                e1.printStackTrace();
            }

            loggerError.error(errmsg);
        }

        print += " " + Help.nowFormat() + " in "
                + Help.getDoubleValueFormatted((System.currentTimeMillis() - time) / 1000.0, 3) + " s. ****";

        Help.print(print);
    }

    public void updateOrderByOrderBean(Order order, OrderBean orderBean) {

        order.map(orderBean);
    }

    public void updateOrderByOrderBean(OrderBean orderBeanApi, String father, Order o) throws InvalidKeyException,
            RestClientException, UnsupportedEncodingException, NoSuchAlgorithmException, MalformedURLException {

        if (!configuration.isDemo()) {

            String uuid = orderBeanApi.getId();
            orderRepository.deleteByUuid(uuid);

            double totals = TradeHelper.calculateOrderTotal(orderBeanApi, orderBeanApi.getDirection());

            Order order = new Order(orderBeanApi, configuration.getMarket().getMarketName(),
                    configuration.getTimeRange(), uuid, totals, father);

            order.setConfiguration(configuration);

            orderRepository.save(order);

        } else {

            // dejamos la orden en abierto almenos 2 minutos
            boolean afterTimeOpen = TradeHelper.nowIsAfterThanSellTime(orderBeanApi.getUpdatedAt(), 120);

            if (afterTimeOpen) {

                String uuid = orderBeanApi.getId();
                orderRepository.deleteByUuid(uuid);

                // cuando hemos dejado la orden en abierto 2 min
                // Cambiamos la orden al siguiente estado para guardarla
                // nos vendra en OPRN hay que pasarla a CLOSED
                orderBeanApi.setStatus(AppConstants.CLOSED);

                double totals = TradeHelper.calculateOrderTotal(orderBeanApi, orderBeanApi.getDirection());

                Order order = new Order(orderBeanApi, configuration.getMarket().getMarketName(),
                        configuration.getTimeRange(), uuid, totals, father);

                order.setConfiguration(configuration);

                orderRepository.save(order);

            }

        }
    }

    public OrderBean getOrderById(Order o) throws InvalidKeyException,
            RestClientException,
            UnsupportedEncodingException,
            NoSuchAlgorithmException,
            MalformedURLException,
            IOException {

        // Modo DEMO: se respeta el comportamiento original
        if (configuration.isDemo()) {
            return o.getOrderBean();
        }

        // Necesitamos el símbolo en formato Bittrex (p.ej. "USDT-BTC") para Binance
        final String market = configuration.getMarket().getMarketName();

        // El uuid puede ser un orderId numérico o un origClientOrderId alfanumérico
        final String uuid = o.getUuid();
        Long orderId = null;
        String origClientOrderId = null;
        try {
            orderId = Long.valueOf(uuid);           // case: Binance orderId (numérico)
        } catch (NumberFormatException nfe) {
            origClientOrderId = uuid;               // case: clientOrderId (no numérico)
        }

        // Llama al adaptador Binance → retorna tu DTO OrderBean
        try {
            return port.getOrderById(market, orderId, origClientOrderId);
        } catch (IOException ioe) {
            // Puedes mapear aquí a RestClientException si tu capa lo espera
            throw ioe;
        }
    }

    /**
     *
     * PASO 1 -> BUY AND OPEN
     *
     */
    public void isToBuy(boolean isToBuy, List<Order> ordersList, double last, int timeRange, String marketSymbol,
            double getNegativeMarginPer, int maxOrders, double marginAfterSell) throws InvalidKeyException,
            MalformedURLException, UnsupportedEncodingException, NoSuchAlgorithmException, IOException {

        if (isToBuy) {
            if (chechBeforeToBuy(ordersList, last, getNegativeMarginPer, maxOrders, marginAfterSell)) {
                Buy(timeRange, marketSymbol, ordersList.size(), last);
            }

        }
    }

    /**
     *
     * PASO 2 -> BUY AND OPEN
     *
     * @throws IOException
     *
     */
    public void isBuyAndOpen(Order o, String origClientOrderId)
            throws InvalidKeyException, RestClientException, NoSuchAlgorithmException, IOException {
        /**
         * // FALTA SI AL CANCELAR HAY PARTIAL FILL
         */
        if (StrategyHelper.isBuyAndOpen(o.getDirection(), o.getStatus())) {
            if (nowIsAfterThanOrderUpdate) {
                if (!isToBuy) {

                    cancelBuy(o, origClientOrderId);
                }
            }
        }
    }

    public void cancelBuy(Order o, String origClientOrderId) throws InvalidKeyException,
            NoSuchAlgorithmException,
            MalformedURLException,
            UnsupportedEncodingException,
            IOException,
            RestClientException {

        final String uuid = o.getUuid();

        // DEMO: mismo comportamiento que tenías
        if (configuration.isDemo()) {
            orderRepository.deleteByUuid(uuid);
            TradeHelper.prepareCancelBuyPrint(uuid, configuration.getMarket().getMarketName());
            return;
        }

        // De Bittrex → Binance:
        // Binance permite cancelar por orderId (numérico) o por origClientOrderId (string).
        Long orderId = null;
        //String origClientOrderId = null;
        try {
            orderId = Long.valueOf(uuid);           // si el uuid es numérico -> orderId
        } catch (NumberFormatException nfe) {
            origClientOrderId = uuid;               // si no, es un clientOrderId
        }

        String market = configuration.getMarket().getMarketName();
        boolean cancelled = false;

        // Intento de cancelación con el símbolo principal
        cancelled = port.Cancel(market, orderId, origClientOrderId);

        if (cancelled) {
            if (o.getFillQuantity() > 0) {
                // Parte ejecutada: crea Order con remanente y limpia el registro original
                updateCancelOrderWhenRemaining(uuid, null);
            } else {
                // Sin fills: borra directamente
                orderRepository.deleteByUuid(uuid);
            }
            TradeHelper.prepareCancelBuyPrint(uuid, configuration.getMarket().getMarketName());
        } else {
            // Si llega aquí sin excepción y no se canceló, decide tu estrategia:
            // - log.warn("No se pudo cancelar la orden {}", uuid);
            // - o lanzar una excepción propia.
            // Por compatibilidad, no lanzamos aquí.
        }
    }

    /**
     *
     * PASO 3 -> BUY AND CLOSE
     *
     */
    public void isBuyAndClose(Order order, double last) throws InvalidKeyException, MalformedURLException,
            UnsupportedEncodingException, NoSuchAlgorithmException, IOException, Exception {

        if (StrategyHelper.isBuyAndClose(order.getDirection(), order.getStatus())) {
            if (order.getFillQuantity() > 0) {
                if (isToSell) {

                    Sell(order, last);
                }
            } else {
                orderRepository.deleteByUuid(order.getUuid());
            }
        }
    }

    public void Sell(Order orderBuy, double last) throws InvalidKeyException,
            MalformedURLException,
            UnsupportedEncodingException,
            NoSuchAlgorithmException,
            IOException,
            Exception {

        double totalToSellNet = TradeHelper.getTotalToSellNet(orderBuy, last);
        double minimumGain = TradeHelper.getMinimumGain(totalToSellNet, configuration.getMinGainOrder());
        double ganancias = TradeHelper.getSellGain(totalToSellNet, orderBuy);

        Help.print("Minimos : Gain > MiniGain = "
                + Help.getDoubleValueFormatted(ganancias) + " > "
                + Help.getDoubleValueFormatted(minimumGain) + " -> "
                + (ganancias >= minimumGain));

        if (!configuration.isDemo()) {
            if (ganancias >= minimumGain) {
                // 1) Intentar vender (SELL LIMIT) con la misma estrategia que tenías
                UuidResponse uuidResponse = sendSell(orderBuy, last, ganancias);

                if (uuidResponse.isSuccess()) {
                    // 2) Consultar la orden recién creada en Binance y guardarla
                    final String market = configuration.getMarket().getMarketName(); // p.ej. "USDT-BTC"
                    final String uuid = uuidResponse.getResult().getUuid();

                    // orderId numérico vs clientOrderId alfanumérico
                    Long orderId = parseLongOrNull(uuid);
                    String origClientOrderId = (orderId == null ? uuid : null);

                    OrderBean orderSell = port.getOrderById(market, orderId, origClientOrderId);

                    saveOrderWhenSell(orderSell, orderBuy);

                    TradeHelper.preparePreSellPrint(
                            uuidResponse.getResult().getUuid(),
                            ganancias,
                            configuration.getMarket().getBaseCurrency());

                } else {
                    Help.print(uuidResponse.getMessage());
                }
            } else {
                // Si no cumple mínimo, no vendemos (como hacías).
                // Puedes añadir logging si quieres.
            }

        } else {
            // === DEMO ===
            if (ganancias >= minimumGain) {
                OrderBean orderSellBean = TradeHelper.createSellLimit_DEMO(
                        orderBuy,
                        last,
                        configuration.getMarket().getMarketName(),
                        configuration.getTimeRange());

                saveOrderWhenSell(orderSellBean, orderBuy);

                TradeHelper.preparePreSellPrint(
                        orderSellBean.getId(),
                        ganancias,
                        configuration.getMarket().getBaseCurrency());

            } else {
                TradeHelper.prepareLossesPrint(
                        ganancias,
                        last,
                        "demo",
                        configuration.getMarket().getMarketName());
            }
        }
    }

// Helper: convierte String a Long si es numérico, o null si no lo es
    private static Long parseLongOrNull(String s) {
        if (s == null) {
            return null;
        }
        try {
            return Long.valueOf(s);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /**
     * Helper: intenta SELL LIMIT en Binance y devuelve UuidResponse (compat
     * Bittrex).
     */
    private UuidResponse trySell(BittrexApi_BinancePort port,
            String marketBittrexFormat, // p.ej. "USDT-BTC"
            double quantity,
            double limitPrice,
            boolean demo) {
        UuidResponse resp = new UuidResponse();
        if (demo) {
            try {
                if (BinanceSignedClient.shouldValidateDemoOrders()) {
                    port.testOrderLimitAuto(marketBittrexFormat, "SELL", String.valueOf(quantity), String.valueOf(limitPrice), clientOrderIdForDemo("SELL"));
                }
            } catch (Exception validationEx) {
                resp.setSuccess(false);
                resp.setMessage(validationEx.getMessage() == null ? "ERROR" : validationEx.getMessage());
                resp.setResult(null);
                return resp;
            }

            Uuid u = new Uuid();
            u.setUuid("DEMO-" + System.currentTimeMillis());
            resp.setResult(u);
            resp.setSuccess(true);
            resp.setMessage("OK (demo)");
            return resp;
        }
        try {
            // Ajusta stepSize/tickSize automáticamente y valida minNotional
            OrderBean ob = port.postOrderLimitAuto(marketBittrexFormat, "SELL", String.valueOf(quantity), String.valueOf(limitPrice), null);

            Uuid u = new Uuid();
            u.setUuid(ob.getId()); // usamos el orderId de Binance como uuid
            resp.setResult(u);
            resp.setSuccess(true);
            resp.setMessage("OK");
            return resp;

        } catch (Exception ex) {
            resp.setSuccess(false);
            resp.setMessage(ex.getMessage() == null ? "ERROR" : ex.getMessage());
            resp.setResult(null);
            return resp;
        }
        // Binance suele responder con body JSON {"code":...,"msg":"..."}
        // Normaliza mensajes a tus constantes legacy:

    }

    public OrderBean postOrderLimitAuto(String bittrexSymbol,
            String side,
            String quantity,
            String limitPrice,
            String clientOrderId) throws IOException {
        return port.postOrderLimitAuto(bittrexSymbol, side, quantity, limitPrice, clientOrderId);
    }

    /**
     * MIGRADO a Binance manteniendo UuidResponse y la misma semántica de
     * reintentos.
     */
    private UuidResponse sendSell(Order orderBuy, double last, double ganancias)
            throws java.net.MalformedURLException,
            java.io.UnsupportedEncodingException,
            NoSuchAlgorithmException,
            InvalidKeyException,
            IOException,
            Exception {

        // 1) Intento con el market tal cual
        UuidResponse uuidResponse = trySell(
                port, // <-- BittrexApi_BinancePort inyectado en tu clase
                configuration.getMarket().getMarketName(), // p.ej. "USDT-BTC"
                orderBuy.getFillQuantity(),
                last,
                configuration.isDemo()
        );

        // 2) Si el mercado es inválido, reintenta con el alternativo
        if (!uuidResponse.isSuccess()
                && uuidResponse.getMessage() != null
                && uuidResponse.getMessage().contains(AppConstants.ERROR_INVALID_MARKET)) {

            String altMarket = configuration.getMarket().getMarketName();
            uuidResponse = trySell(
                    port,
                    altMarket,
                    orderBuy.getFillQuantity(),
                    last,
                    configuration.isDemo()
            );
        }

        // 3) Si no hay fondos suficientes, calcula disponible y reintenta
        if (!uuidResponse.isSuccess()
                && uuidResponse.getMessage() != null
                && uuidResponse.getMessage().contains(AppConstants.ERROR_INSUFFICIENT_FUNDS)) {

            // En una venta, el asset a vender suele ser el ASSET "quote" del par Bittrex (p.ej., en USDT-BTC vendes BTC)
            // Ajusta según tu modelo: en Bittrex llamabas a getMarketCurrency(). Lo mantenemos:
            String assetToSell = configuration.getMarket().getMarketCurrency();

            Balance balance = port.getBalanceByCurrencySymbol(assetToSell);
            double available = (balance != null ? balance.getAvailable() : 0.0);

            String altMarket =configuration.getMarket().getMarketName();
            uuidResponse = trySell(
                    port,
                    altMarket,
                    available,
                    last,
                    configuration.isDemo()
            );
        }

        return uuidResponse;
    }

    public void saveOrderWhenSell(OrderBean orderSell, Order orderBuy) throws InvalidKeyException, RestClientException,
            UnsupportedEncodingException, NoSuchAlgorithmException, MalformedURLException {

// OrderBean orderSell = (OrderBean) BittrexApi.getOrderById(configuration,
// uuidOrderSell);
        createOrderHistoric(orderBuy);

        double totals = TradeHelper.calculateOrderTotal(orderSell, orderSell.getDirection());

        Order orders = new Order(orderSell, configuration.getMarket().getMarketName(), configuration.getTimeRange(),
                orderSell.getId(), totals, orderBuy.getUuid());

        orders.setConfiguration(configuration);

        orderRepository.save(orders);

        orderRepository.deleteByUuid(orderBuy.getUuid());

    }

    /**
     *
     * PASO 4 -> SELL AND OPEN
     *
     * @throws IOException
     *
     */
    public void isSellAndOpen(Order o)
            throws InvalidKeyException, RestClientException, NoSuchAlgorithmException, IOException {
        /**
         * // FALTA SI ESTA EN SELL Y OPEN MUCHO RTO Y YA NO ESTA EN VENTA
         * MIRAMOS SI OBTENEMOS VENEFICIO Y VENDEMOS O CANCELAMOS VENTA
         */
        if (StrategyHelper.isSellAndOpen(o.getDirection(), o.getStatus())) {
            if (nowIsAfterThanOrderUpdate) {
                if (!isToSell) {

                    cancelSell(o);
                }
            }
        }
    }
// Helper: parsea uuid a orderId (numérico) o clientOrderId (string)

    private static class OrderIdRef {

        final Long orderId;
        final String clientOrderId;

        OrderIdRef(Long orderId, String clientOrderId) {
            this.orderId = orderId;
            this.clientOrderId = clientOrderId;
        }

        static OrderIdRef fromUuid(String uuid) {
            try {
                return new OrderIdRef(Long.valueOf(uuid), null);
            } catch (NumberFormatException nfe) {
                return new OrderIdRef(null, uuid);
            }
        }
    }

// Helper: intenta cancelar con un market, maneja -2011 como éxito
    private boolean cancelWithMarket(String market, OrderIdRef ref) throws IOException {
        return port.Cancel(market, ref.orderId, ref.clientOrderId); // -2011 "Unknown order" => trátalo como ya cancelada
    }

    public void cancelSell(Order o) throws InvalidKeyException,
            NoSuchAlgorithmException,
            MalformedURLException,
            UnsupportedEncodingException,
            IOException {

        final String uuid = o.getUuid();

        // DEMO
        if (configuration.isDemo()) {
            restoreOrderHistoric(o.getFather(), uuid);
            TradeHelper.prepareCancelSellPrint(uuid, configuration.getMarket().getMarketName());
            return;
        }

        // 1) Preferir el símbolo de la propia orden si lo tienes almacenado
        String market = (o.getMarketName() != null && !o.getMarketName().isBlank())
                ? o.getMarketName()
                : configuration.getMarket().getMarketName();

        OrderIdRef ref = OrderIdRef.fromUuid(uuid);
        boolean cancelled = false;

        try {
            // 2) Intento principal
            cancelled = cancelWithMarket(market, ref);
        } catch (IOException ex) {
            // 3) Retry solo si el símbolo es inválido
            String msg = ex.getMessage() != null ? ex.getMessage() : "";
//        boolean invalidSymbol = msg.contains(ERR_INVALID_SYMBOL) || msg.toLowerCase().contains("invalid symbol");
            boolean invalidSymbol = msg.toLowerCase().contains("invalid symbol");
            if (invalidSymbol) {
                String altMarket = market;
                cancelled = cancelWithMarket(altMarket, ref);
            } else {
                throw ex;
            }
        }

        if (cancelled) {
            if (o.getFillQuantity() > 0) {
                updateCancelOrderWhenRemaining(uuid, null);
            } else {
                updateCancelOrderSellAndOpen(o.getFather(), uuid);
            }
            TradeHelper.prepareCancelSellPrint(uuid, configuration.getMarket().getMarketName());
        } else {
            // opcional: log.warn("No se pudo cancelar la orden SELL {}", uuid);
        }
    }

    /**
     *
     * PASO 5 -> SELL AND CLOSE
     *
     */
    public void isSellAndClose(Order orderSell) throws InvalidKeyException, RestClientException,
            UnsupportedEncodingException, NoSuchAlgorithmException, MalformedURLException {

        if (StrategyHelper.isSellAndClose(orderSell.getDirection(), orderSell.getStatus())) {

            OrderHistoric orderHistoricBuyTemp = orderHistoricRepository.findByUuid(orderSell.getFather());
            Order orderBuyh = orderHistoricBuyTemp.getOrder(configuration);
            OrderBean orderBeanBuy = orderBuyh.getOrderBean();

            double costBuyAt = TradeHelper.calculateOrderTotal(orderBeanBuy.getCommission(), orderBeanBuy.getProceeds(),
                    orderBeanBuy.getDirection());
            double costSellAt = TradeHelper.calculateOrderTotal(orderSell.getCommission(), orderSell.getProceeds(),
                    orderSell.getDirection());

            Transaction transaction = createTransaction(orderBeanBuy, orderSell, costBuyAt, costSellAt);
            transactionRepository.save(transaction);

            deleteOrderAndCreateHistoric(orderSell.getUuid());

            if (configuration.getEmail()) {

                new Thread(new Runnable() {
                    public void run() {

                        if (configuration.getUser() != null) {

                            try {
                                Help.sendEmail(configuration.getUser().getEmail(), AppConstants.SUBJECT_BITBOTCOINS,
                                        Help.buildBody(transaction, configuration.getUser().getName(),
                                                configuration.getMarket().getLogoUrl(), configuration.getBotName()));
                            } catch (MessagingException e) {
                                e.printStackTrace();
                            }
                        }
                    }
                }).start();
            }

            TradeHelper.prepareSellPrint(orderSell, transaction, configuration);
        }
    }

    public Transaction createTransaction(OrderBean ordersBuy, Order ordersSell, double costBuyAt, double costSellAt) {

        return new Transaction(null, configuration.getMarket().getMarketName(), configuration.getId(),
                ordersBuy.getLimit(), ordersSell.getLimit_(), Help.getDoubleFormatted(costBuyAt),
                Help.getDoubleFormatted(costSellAt), Help.getDoubleFormatted(costSellAt - costBuyAt),
                configuration.getMarket().getBaseCurrency(), Help.now().toString());
    }

    private void deleteOrderAndCreateHistoric(String uuid) {

        Order order = orderRepository.findByUuid(uuid);

        if (order != null) {

            createOrderHistoric(order);
            orderRepository.deleteByUuid(uuid);
        }
    }

    private void createOrderHistoric(Order order) {

        OrderHistoric orderHistoric = new OrderHistoric(order);
        orderHistoricRepository.save(orderHistoric);

    }

    /**
     *
     * Al cancelarse la order que estaba en sell y open recuperamos la ordern
     * padre de internet y la borramos del historico para meterla otra vez en
     * ordenes para poder venderla. tambien borramos la orden de venta en estado
     * onpen y sell
     *
     */
    public void updateCancelOrderSellAndOpen(String uuidFather, String uuidSell) throws InvalidKeyException,
            RestClientException, UnsupportedEncodingException, NoSuchAlgorithmException, MalformedURLException {

        // OrderBean orderBuy = (OrderBean) BittrexApi.getOrderById(configuration,
        // uuidFather);
        OrderHistoric orderHistoricBuy = orderHistoricRepository.findByUuid(uuidFather);

        Order order = orderHistoricBuy.getOrder(configuration);

        OrderBean orderBuy = order.getOrderBean();

        double totals = TradeHelper.calculateOrderTotal(orderBuy, orderBuy.getDirection());

        Order orders = new Order(orderBuy, configuration.getMarket().getMarketName(), configuration.getTimeRange(),
                uuidFather, totals, null);

        orders.setConfiguration(configuration);

        orderRepository.save(orders);

        orderHistoricRepository.deleteByUuid(uuidFather);
        orderRepository.deleteByUuid(uuidSell);

    }

    public void restoreOrderHistoric(String fatherUid, String uuidToDelet) {

        OrderHistoric orderHistoricBuy = orderHistoricRepository.findByUuid(fatherUid);

        Order order = orderHistoricBuy.getOrder(configuration);

        order = orderRepository.save(order);

        orderRepository.deleteByUuid(uuidToDelet);
        orderHistoricRepository.delete(orderHistoricBuy);

    }

// ... y el método:
    public Balance getBalanceByCurrencySymbol(String asset) throws IOException {
        try {
            if (asset == null || asset.trim().isEmpty()) {
                throw new IllegalArgumentException("asset vacío");
            }
            final String norm = normalizeAsset(asset);

            List<Balance> all = port.getAccountInfo(); // ya devuelve DTOs
            for (Balance b : all) {
                String cur = b.getCurrencySymbol();
                if (cur != null && cur.equalsIgnoreCase(norm)) {
                    return b;
                }
            }
            // Si no está, devolvemos Balance 0 para evitar NPE aguas abajo
            return new Balance(norm, 0.0, 0.0, null);
        } catch (IOException e) {
            throw e;
        } catch (Exception e) {
            throw new IOException(e);
        }
    }

    private static String normalizeAsset(String asset) {
        String s = asset.trim().toUpperCase();
        if ("BCC".equals(s)) {
            s = "BCH"; // alias típico, añade los tuyos
        }
        return s;
    }

//    private static String normalizeAsset(String asset) {
//        String s = asset.trim().toUpperCase();
//        // Aliases comunes (ejemplos, añade los tuyos si los usas)
//        if (s.equals("BCH") || s.equals("BCC")) {
//            s = "BCH";
//        }
//        return s;
//    }
    public void updateCancelOrderWhenRemaining(String uuid, String father)
            throws InvalidKeyException,
            RestClientException,
            UnsupportedEncodingException,
            NoSuchAlgorithmException,
            MalformedURLException,
            IOException {

        // 1) Preparar identificadores para Binance (orderId numérico u origClientOrderId alfanumérico)
        Long orderId = null;
        String origClientOrderId = null;
        try {
            orderId = Long.valueOf(uuid);             // si es numérico -> orderId
        } catch (NumberFormatException nfe) {
            origClientOrderId = uuid;                 // si no, lo tratamos como clientOrderId
        }

        // 2) Símbolo en formato Bittrex (p.ej. "USDT-BTC") requerido por el port
        String market = configuration.getMarket().getMarketName();

        // 3) Obtener la orden desde Binance vía adaptador (con fallback de símbolo alternativo)
        OrderBean order;
        try {
            order = port.getOrderById(market, orderId, origClientOrderId);
        } catch (IOException ex) {
            // Fallback si el símbolo fuera inválido (equivalente a tu manejo con ERROR_INVALID_MARKET)
            String altMarket = market;
            order = port.getOrderById(altMarket, orderId, origClientOrderId);
        }

        // 4) Calcular totales con tu helper (se mantiene tu lógica original)
        double totals = TradeHelper.calculateOrderTotal(order, order.getDirection());

        // 5) Construir Order de dominio y persistir
        Order orders = new Order(
                order,
                configuration.getMarket().getMarketName(),
                configuration.getTimeRange(),
                uuid,
                totals,
                father
        );
        orders.setConfiguration(configuration);

        orderRepository.save(orders);
        orderRepository.deleteByUuid(uuid);
    }

    /**
     *
     * BUY METHODS
     *
     */
    public boolean chechBeforeToBuy(List<Order> ordersList, double last, double marginPercenage, double maxOrders,
            double marginAfterSell) {

        // si no hay ordenes diponibles return false
        if (!TradeHelper.areTotalOrdersAvailable(ordersList, maxOrders)) {
            return false;
        }

        OrderHistoric lastSellOrder = this.orderHistoricRepository.findByLasOrderSold(configuration.getId(),
                configuration.getTimeRange());

        if (lastSellOrder != null) {

            // si la ultima orden no paso el tiempo de sleep probaremos el margen
            if (!TradeHelper.nowIsAfterThanSellTime(lastSellOrder.getUpdatedAt(), configuration.getSleepAfterSell())) {

                // probar si pasa el margen
                return TradeHelper.hasMarginBetweenOrders(last, lastSellOrder.getLimit_(), marginAfterSell, true);
            }
        }

        boolean nowIsAfterThanOrderUpdate = true;
        boolean isMarginOk = true;

        for (Order o : ordersList) {
            if (o.getDirection().equals("BUY")) {
                nowIsAfterThanOrderUpdate = TradeHelper.isAfterSleepBuy(nowIsAfterThanOrderUpdate, o.getUpdatedAt(),
                        configuration.getTimeRange());
                isMarginOk = TradeHelper.hasMarginBetweenOrders(last, o.getLimit_(), marginPercenage, isMarginOk);
                if (!nowIsAfterThanOrderUpdate || !isMarginOk) {
                    return false;
                }
            }
        }
        return true;
    }

    public void Buy(int timeRange, String marketSymbol, int numOrders, double last)
            throws InvalidKeyException,
            MalformedURLException,
            UnsupportedEncodingException,
            NoSuchAlgorithmException,
            IOException {

        double totalToExpend = TradeHelper.getDisponible(numOrders, configuration, port);
        Double totalCoin = TradeHelper.getTotalCoinLessTax(last, totalToExpend);
        boolean isInvalidMarket = false; // se mantiene por compat (si tu sendBuy lo usa)

        if (!configuration.isDemo()) {

            if (totalToExpend > 0.0) {
                // Colocar BUY (LIMIT) usando el helper migrado a Binance
                UuidResponse uuidResponse = sendBuy(marketSymbol, last, totalCoin, isInvalidMarket);

                if (uuidResponse.isSuccess()) {
                    // Consultar la orden en Binance para guardar el OrderBean
                    final String uuid = uuidResponse.getResult().getUuid();
                    Long orderId = parseLongOrNull(uuid);
                    String origClientOrderId = (orderId == null ? uuid : null);

                    OrderBean order = port.getOrderById(marketSymbol, orderId, origClientOrderId);

                    saveOrderWhenBuy(order);

                    TradeHelper.preparePreBuyPrint(marketSymbol, last, uuidResponse.getResult().getUuid());

                } else {
                    Help.print(uuidResponse.getMessage());
                }
            } else {
                Help.print(AppConstants.ERROR_INSUFFICIENT_FUNDS);
                Help.print("last " + Help.getDoubleValueFormatted(last));
                Help.print("total to espend: " + Help.getDoubleValueFormatted(totalToExpend));
                Help.print("total coin: " + Help.getDoubleValueFormatted(totalCoin));
            }

        } else {
            // DEMO: se mantiene
            OrderBean order = TradeHelper.createBuyLimit_DEMO(
                    last,
                    totalCoin,
                    totalToExpend,
                    configuration.getMarket().getMarketName(),
                    configuration.getTimeRange()
            );

            saveOrderWhenBuy(order);
            TradeHelper.preparePreBuyPrint(marketSymbol, last, order.getId());
        }
    }

    private UuidResponse sendBuy(String marketSymbol, double last, double quantity, boolean isInvalidMarket) {
        UuidResponse resp = new UuidResponse();

        if (configuration.isDemo()) {
            try {
                if (BinanceSignedClient.shouldValidateDemoOrders()) {
                    port.testOrderLimitAuto(marketSymbol, "BUY", String.valueOf(quantity), String.valueOf(last), clientOrderIdForDemo("BUY"));
                }
            } catch (Exception validationEx) {
                resp.setSuccess(false);
                resp.setMessage(validationEx.getMessage() == null ? "ERROR" : validationEx.getMessage());
                resp.setResult(null);
                return resp;
            }

            tor.strategy.bitbotcoins.bean.Uuid u = new tor.strategy.bitbotcoins.bean.Uuid();
            u.setUuid("DEMO-" + System.currentTimeMillis());
            resp.setResult(u);
            resp.setSuccess(true);
            resp.setMessage("OK (demo)");
            return resp;
        }

        try {
            // LIMIT BUY autoajustada (precision + minNotional)
            OrderBean ob = port.postOrderLimitAuto(marketSymbol, "BUY", String.valueOf(quantity), String.valueOf(last), null);

            tor.strategy.bitbotcoins.bean.Uuid u = new tor.strategy.bitbotcoins.bean.Uuid();
            u.setUuid(ob.getId()); // usamos orderId de Binance como uuid
            resp.setResult(u);
            resp.setSuccess(true);
            resp.setMessage("OK");
            return resp;

        } catch (Exception ex) {
            resp.setSuccess(false);
            resp.setMessage(ex.getMessage() == null ? "ERROR" : ex.getMessage());
            resp.setResult(null);
            return resp;
        }
    }

 
    public OrderBean postOrderMarketAuto(String bittrexSymbol,
            String side,
            String quantity,
            String clientOrderId) throws IOException {
        return port.postOrderMarketAuto(bittrexSymbol, side, quantity, clientOrderId);
    }

    public OrderBean postOrder(String bittrexMarket,
            String side,
            String type,
            String timeInForce,
            String quantity,
            String price,
            String newClientOrderId) throws IOException {
        return port.postOrder(bittrexMarket, side, type, timeInForce, quantity, price, newClientOrderId);
    }

    private String clientOrderIdForDemo(String side) {
        String userName = configuration != null && configuration.getUser() != null
                ? configuration.getUser().getName()
                : "bitbotcoins";
        String safeUser = userName == null ? "bitbotcoins" : userName.replaceAll("[^A-Za-z0-9_-]", "");
        if (safeUser.isBlank()) {
            safeUser = "bitbotcoins";
        }
        return (side + "-DEMO-" + safeUser + "-" + System.currentTimeMillis());
    }

    public void saveOrderWhenBuy(OrderBean order) throws InvalidKeyException, RestClientException,
            UnsupportedEncodingException, NoSuchAlgorithmException, MalformedURLException {

        double totals = TradeHelper.calculateOrderTotal(order, order.getDirection());

        Order orders = new Order(order, configuration.getMarket().getMarketName(), configuration.getTimeRange(),
                order.getId(), totals, null);

        orders.setConfiguration(configuration);

        orderRepository.save(orders);
    }

}
