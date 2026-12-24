/*
 * Copyright (c) 2026, DataHoarder6 <datahoarder6@gmail.com>
 * All rights reserved.
 *
 * Redistribution and use in source and binary forms, with or without
 * modification, are permitted provided that the following conditions are met:
 *
 * 1. Redistributions of source code must retain the above copyright notice, this
 *    list of conditions and the following disclaimer.
 * 2. Redistributions in binary form must reproduce the above copyright notice,
 *    this list of conditions and the following disclaimer in the documentation
 *    and/or other materials provided with the distribution.
 *
 * THIS SOFTWARE IS PROVIDED BY THE COPYRIGHT HOLDERS AND CONTRIBUTORS "AS IS" AND
 * ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT LIMITED TO, THE IMPLIED
 * WARRANTIES OF MERCHANTABILITY AND FITNESS FOR A PARTICULAR PURPOSE ARE
 * DISCLAIMED. IN NO EVENT SHALL THE COPYRIGHT OWNER OR CONTRIBUTORS BE LIABLE FOR
 * ANY DIRECT, INDIRECT, INCIDENTAL, SPECIAL, EXEMPLARY, OR CONSEQUENTIAL DAMAGES
 * (INCLUDING, BUT NOT LIMITED TO, PROCUREMENT OF SUBSTITUTE GOODS OR SERVICES;
 * LOSS OF USE, DATA, OR PROFITS; OR BUSINESS INTERRUPTION) HOWEVER CAUSED AND
 * ON ANY THEORY OF LIABILITY, WHETHER IN CONTRACT, STRICT LIABILITY, OR TORT
 * (INCLUDING NEGLIGENCE OR OTHERWISE) ARISING IN ANY WAY OUT OF THE USE OF THIS
 * SOFTWARE, EVEN IF ADVISED OF THE POSSIBILITY OF SUCH DAMAGE.
 */
package com.datahoarder6.guidepriceshiftall;

import java.util.Arrays;
import java.util.concurrent.atomic.AtomicReference;
import net.runelite.api.Client;
import net.runelite.api.KeyCode;
import net.runelite.api.Menu;
import net.runelite.api.MenuAction;
import net.runelite.api.MenuEntry;
import net.runelite.api.events.PostMenuSort;
import net.runelite.api.gameval.InterfaceID;
import net.runelite.api.widgets.WidgetUtil;
import org.junit.Before;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertSame;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import static org.mockito.ArgumentMatchers.any;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class GuidePriceShiftAllPluginTest
{
	private static final int PRICECHECKER = WidgetUtil.packComponentId(InterfaceID.GE_PRICECHECKER_SIDE, 0);
	private static final int OTHER_INTERFACE = 0x12340000;

	@Mock
	Client client;

	@Mock
	Menu menu;

	@InjectMocks
	GuidePriceShiftAllPlugin plugin;

	private MenuEntry[] entries;

	@Before
	public void before()
	{
		lenient().when(client.getMenu()).thenReturn(menu);
		lenient().when(menu.getMenuEntries()).thenAnswer(invocation -> Arrays.copyOf(entries, entries.length));
		lenient().doAnswer(invocation ->
		{
			entries = invocation.getArgument(0);
			return null;
		}).when(menu).setMenuEntries(any(MenuEntry[].class));
	}

	private void shiftHeld()
	{
		when(client.isKeyPressed(KeyCode.KC_SHIFT)).thenReturn(true);
	}

	private MenuEntry menu(String option, MenuAction action, int param1)
	{
		MenuEntry entry = mock(MenuEntry.class);
		AtomicReference<MenuAction> type = new AtomicReference<>(action);
		lenient().when(entry.getOption()).thenReturn(option);
		lenient().when(entry.getParam1()).thenReturn(param1);
		lenient().when(entry.getType()).thenAnswer(invocation -> type.get());
		lenient().doAnswer(invocation ->
		{
			type.set(invocation.getArgument(0));
			return null;
		}).when(entry).setType(any(MenuAction.class));
		return entry;
	}

	private MenuEntry[] savedEntries()
	{
		ArgumentCaptor<MenuEntry[]> captor = ArgumentCaptor.forClass(MenuEntry[].class);
		verify(menu).setMenuEntries(captor.capture());
		return captor.getValue();
	}

	@Test
	public void testAddAllPromotedOverAddAndBecomesTopAction()
	{
		shiftHeld();
		entries = new MenuEntry[]{
			menu("Add-All", MenuAction.CC_OP_LOW_PRIORITY, PRICECHECKER),
			menu("Examine", MenuAction.CC_OP, PRICECHECKER),
			menu("Add", MenuAction.CC_OP, PRICECHECKER)
		};

		plugin.onPostMenuSort(new PostMenuSort());

		MenuEntry[] result = savedEntries();
		assertEquals(3, result.length);
		assertEquals("Add", result[0].getOption());
		assertEquals("Examine", result[1].getOption());
		assertEquals("Add-All", result[2].getOption());
		assertEquals(MenuAction.CC_OP, result[2].getType());
	}

	@Test
	public void testAddAllDisplacesDrop()
	{
		shiftHeld();
		MenuEntry addAll = menu("<col=ffffff>Add-All</col>", MenuAction.CC_OP_LOW_PRIORITY, PRICECHECKER);
		entries = new MenuEntry[]{
			addAll,
			menu("Examine", MenuAction.CC_OP, PRICECHECKER),
			menu("Drop", MenuAction.CC_OP, PRICECHECKER)
		};

		plugin.onPostMenuSort(new PostMenuSort());

		MenuEntry[] result = savedEntries();
		assertEquals(3, result.length);
		assertSame(addAll, result[2]);
		assertEquals(MenuAction.CC_OP, result[2].getType());
		assertEquals("Drop", result[0].getOption());
		assertEquals("Examine", result[1].getOption());
	}

	@Test
	public void testShiftNotHeldLeavesMenuUnchanged()
	{
		entries = new MenuEntry[]{
			menu("Add-All", MenuAction.CC_OP_LOW_PRIORITY, PRICECHECKER),
			menu("Add", MenuAction.CC_OP, PRICECHECKER)
		};

		plugin.onPostMenuSort(new PostMenuSort());

		verify(menu, never()).setMenuEntries(any(MenuEntry[].class));
	}

	@Test
	public void testNonPriceCheckerMenuUnchanged()
	{
		shiftHeld();
		entries = new MenuEntry[]{
			menu("Add-All", MenuAction.CC_OP_LOW_PRIORITY, OTHER_INTERFACE),
			menu("Examine", MenuAction.CC_OP, OTHER_INTERFACE),
			menu("Add", MenuAction.CC_OP, OTHER_INTERFACE)
		};

		plugin.onPostMenuSort(new PostMenuSort());

		verify(menu, never()).setMenuEntries(any(MenuEntry[].class));
	}

	@Test
	public void testAddAllAlreadyTopDoesNothing()
	{
		shiftHeld();
		entries = new MenuEntry[]{
			menu("Examine", MenuAction.CC_OP, PRICECHECKER),
			menu("Add-All", MenuAction.CC_OP, PRICECHECKER)
		};

		plugin.onPostMenuSort(new PostMenuSort());

		verify(menu, never()).setMenuEntries(any(MenuEntry[].class));
	}

	@Test
	public void testPriceCheckerWithoutAddAllUnchanged()
	{
		shiftHeld();
		entries = new MenuEntry[]{
			menu("Examine", MenuAction.CC_OP, PRICECHECKER),
			menu("Add", MenuAction.CC_OP, PRICECHECKER)
		};

		plugin.onPostMenuSort(new PostMenuSort());

		verify(menu, never()).setMenuEntries(any(MenuEntry[].class));
	}

	@Test
	public void testTopNotPriceCheckerEntryUnchanged()
	{
		shiftHeld();
		entries = new MenuEntry[]{
			menu("Add-All", MenuAction.CC_OP_LOW_PRIORITY, PRICECHECKER),
			menu("Examine", MenuAction.CC_OP, PRICECHECKER),
			menu("Drop", MenuAction.CC_OP, OTHER_INTERFACE)
		};

		plugin.onPostMenuSort(new PostMenuSort());

		verify(menu, never()).setMenuEntries(any(MenuEntry[].class));
	}
}
