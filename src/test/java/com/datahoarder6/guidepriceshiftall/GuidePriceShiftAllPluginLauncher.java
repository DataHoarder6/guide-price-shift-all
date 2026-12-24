package com.datahoarder6.guidepriceshiftall;

import net.runelite.client.RuneLite;
import net.runelite.client.externalplugins.ExternalPluginManager;

public class GuidePriceShiftAllPluginLauncher
{
	public static void main(String[] args) throws Exception
	{
		ExternalPluginManager.loadBuiltin(GuidePriceShiftAllPlugin.class);
		RuneLite.main(args);
	}
}
