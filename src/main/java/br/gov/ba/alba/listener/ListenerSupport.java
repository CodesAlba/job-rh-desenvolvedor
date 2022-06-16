package br.gov.ba.alba.listener;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.retry.RetryCallback;
import org.springframework.retry.RetryContext;
import org.springframework.retry.listener.RetryListenerSupport;

public class ListenerSupport extends RetryListenerSupport {
	
	private static final Logger log = LoggerFactory.getLogger(InicializacaoFinalizacaoListener.class);
	
    @Override
    public <T, E extends Throwable> void close(RetryContext context,
      RetryCallback<T, E> callback, Throwable throwable) {
        log.info("##### Error onClose ... .!!!");
        super.close(context, callback, throwable);
    }

    @Override
    public <T, E extends Throwable> void onError(RetryContext context,
      RetryCallback<T, E> callback, Throwable throwable) {
        log.info("##### Error onError ... .!!!");
        super.onError(context, callback, throwable);
    }

    @Override
    public <T, E extends Throwable> boolean open(RetryContext context,
      RetryCallback<T, E> callback) {
        log.info("##### Error onOpen ... .!!!");
        return super.open(context, callback);
    }

}
