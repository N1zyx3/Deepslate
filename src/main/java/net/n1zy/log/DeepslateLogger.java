package net.n1zy.log;

import net.n1zy.config.DeepslateConfig;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Project logger with levelled helpers.
 *
 * <p>{@link #debug(String, Object...)} writes only when {@code debugLogging} is
 * enabled in the persistent config. Other levels delegate directly to SLF4J.
 */
public final class DeepslateLogger {
	private final Logger delegate;

	public DeepslateLogger(String name) {
		this.delegate = LoggerFactory.getLogger(name);
	}

	public boolean isDebugEnabled() {
		try {
			DeepslateConfig config = DeepslateConfig.get();
			return config != null && config.debugLogging;
		} catch (RuntimeException | LinkageError ignored) {
			// Config is unavailable during very early startup; stay quiet.
			return false;
		}
	}

	public void debug(String message, Object... args) {
		if (isDebugEnabled()) {
			delegate.debug(message, args);
		}
	}

	public void info(String message, Object... args) {
		delegate.info(message, args);
	}

	public void warn(String message, Object... args) {
		delegate.warn(message, args);
	}

	public void warn(String message, Throwable throwable) {
		delegate.warn(message, throwable);
	}

	public void error(String message, Object... args) {
		delegate.error(message, args);
	}

	public void error(String message, Throwable throwable) {
		delegate.error(message, throwable);
	}
}
