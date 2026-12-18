/*
 * Copyright (c) 2026, 20pc Nugget <https://github.com/20pc-Nugget>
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
package com.nugget.rudenpcs;

/**
 * Colour of the overhead text (the speech bubble style ignores this).
 */
public enum TextColour
{
	DEFAULT("Default", null),
	RED("Red", "ff3333"),
	ORANGE("Orange", "ff9933"),
	YELLOW("Yellow", "ffff33"),
	GREEN("Green", "33ff33"),
	CYAN("Cyan", "33ffff"),
	PURPLE("Purple", "cc66ff"),
	PINK("Pink", "ff66cc"),
	WHITE("White", "ffffff");

	private final String displayName;
	private final String hex;

	TextColour(final String displayName, final String hex)
	{
		this.displayName = displayName;
		this.hex = hex;
	}

	String wrap(final String text)
	{
		return hex == null ? text : "<col=" + hex + ">" + text;
	}

	@Override
	public String toString()
	{
		return displayName;
	}
}
