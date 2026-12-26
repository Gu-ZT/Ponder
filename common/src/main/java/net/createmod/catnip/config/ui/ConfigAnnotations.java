package net.createmod.catnip.config.ui;

import java.util.Locale;

public class ConfigAnnotations {
	public enum RequiresRestart {
		CLIENT,
		SERVER,
		BOTH;

		public String asComment() {
			return "[@" + name().toLowerCase(Locale.ROOT) + ":requiresRestart]";
		}
	}

	public enum RequiresRelog {
		TRUE;

		public String asComment() {
			return "[@requiresRelog]";
		}
	}

	public enum IntDisplay {
		HEX,
		NORMAL;

		public String asComment() {
			return "[@intDisplay:" + name().toLowerCase(Locale.ROOT) + "]";
		}
	}
}
