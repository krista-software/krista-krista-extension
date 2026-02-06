/*
 * Krista Extension Extension for Krista
 * Copyright (C) 2025 Krista Software
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/>. 
 */

package app.krista.extensions.krista.api;

import app.krista.extension.impl.anno.Domain;
import app.krista.extension.impl.anno.Extension;
import app.krista.extension.impl.anno.Java;

@Java(version = Java.Version.JAVA_21)
@Extension(name = "krista extensions", version ="3.5.7")
@Domain(id = "catEntryDomain_6ac9706d-97ad-4f48-99b4-8d4137714ee6",
        name = "API",
        ecosystemId = "catEntryEcosystem_d3b05047-07b0-4b06-95a3-9fb8f7f608d9",
        ecosystemName = "Krista",
        ecosystemVersion = "f8443fe0-f312-4116-bcb6-4c566dbf17f3")
public class KristaExtension {

}