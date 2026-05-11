package com.generik.dev.vclaim.utils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

public class LZString {

	private static char[] keyStrBase64 = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789+/="
			.toCharArray();
	private static char[] keyStrUriSafe = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789+-$"
			.toCharArray();
	private static Map<char[], Map<Character, Integer>> baseReverseDic = new HashMap<>();
	private static String empty_string = "";

	private LZString() {
		super();
	}

	private static char getBaseValue(char[] alphabet, Character character) {

		Map<Character, Integer> map = baseReverseDic.get(alphabet);
		if (map == null) {
			map = new HashMap<>();
			baseReverseDic.put(alphabet, map);
			for (int i = 0; i < alphabet.length; i++) {
				map.put(alphabet[i], i);
			}
		}
		return (char) map.get(character).intValue();

	}

	public static String compressToBase64(String input) {
		if (input == null) {
			return empty_string;
		}

		String res = LZString._compress(input, 6, a -> keyStrBase64[a]);

		switch (res.length() % 4) { // To produce valid Base64
		default: // When could this happen ?
		case 0:
			return res;
		case 1:
			return res + "===";
		case 2:
			return res + "==";
		case 3:
			return res + "=";
		}
	}

	public static String decompressFromBase64(final String inputStr) {
		if (inputStr == null) {
			return empty_string;
		}
		if (inputStr.equals(empty_string)) {
			return null;
		}
		return LZString._decompress(inputStr.length(), 32, index -> getBaseValue(keyStrBase64, inputStr.charAt(index)));
	}

	public static String compressToUTF16(String input) {
		if (input == null) {
			return empty_string;
		}
		return LZString._compress(input, 15, a -> fc(a + 32)) + " ";
	}

	public static String decompressFromUTF16(final String compressedStr) {
		if (compressedStr == null) {
			return empty_string;
		}
		if (compressedStr.isEmpty()) {
			return null;
		}
		return LZString._decompress(compressedStr.length(), 16384, index -> (char) (compressedStr.charAt(index) - 32));
	}

	public static String compressToEncodedURIComponent(String input) {
		if (input == null) {
			return empty_string;
		}

		return LZString._compress(input, 6, a -> keyStrUriSafe[a]);
	}

	public static String decompressFromEncodedURIComponent(String inputStr) {
		if (inputStr == null) {
			return empty_string;
		}
		if (inputStr.isEmpty()) {
			return null;
		}
		final String urlEncodedInputStr = inputStr.replace(' ', '+');
		return LZString._decompress(urlEncodedInputStr.length(), 32,
				index -> getBaseValue(keyStrUriSafe, urlEncodedInputStr.charAt(index)));
	}

	private abstract static interface CompressFunctionWrapper {
		public abstract char doFunc(int i);
	}

	public static String compress(String uncompressed) {
		return LZString._compress(uncompressed, 16, LZString::fc);
	}

	private static String _compress(String uncompressedStr, int bitsPerChar, CompressFunctionWrapper getCharFromInt) {

		if (uncompressedStr == null) {
			return empty_string;
		}

		Map<String, Integer> context_dictionary = new HashMap<>();
		Set<String> context_dictionaryToCreate = new HashSet<>();
		StringBuilder context_data = new StringBuilder(uncompressedStr.length() / 3);
		String context_c;
		String context_wc;
		String context_w;
		int value;
		int context_enlargeIn;
		int context_dictSize;
		int context_numBits;
		int context_data_val;
		int context_data_position;

		context_w = empty_string;
		context_enlargeIn = 2;
		context_dictSize = 3;
		context_numBits = 2;
		context_data_val = 0;
		context_data_position = 0;

		for (int idx = 0; idx < uncompressedStr.length(); idx += 1) {
			context_c = String.valueOf(uncompressedStr.charAt(idx));
			if (!context_dictionary.containsKey(context_c)) {
				context_dictionary.put(context_c, context_dictSize++);
				context_dictionaryToCreate.add(context_c);
			}

			context_wc = context_w + context_c;
			if (context_dictionary.containsKey(context_wc)) {
				context_w = context_wc;
			} else {
				if (context_dictionaryToCreate.contains(context_w)) {
					if (context_w.charAt(0) < 256) {
						for (int i = 0; i < context_numBits; i++) {
							context_data_val = (context_data_val << 1);
							if (context_data_position == bitsPerChar - 1) {
								context_data_position = 0;
								context_data.append(getCharFromInt.doFunc(context_data_val));
								context_data_val = 0;
							} else {
								context_data_position++;
							}
						}
						value = context_w.charAt(0);
						for (int i = 0; i < 8; i++) {
							context_data_val = (context_data_val << 1) | (value & 1);
							if (context_data_position == bitsPerChar - 1) {
								context_data_position = 0;
								context_data.append(getCharFromInt.doFunc(context_data_val));
								context_data_val = 0;
							} else {
								context_data_position++;
							}
							value = value >> 1;
						}
					} else {
						value = 1;
						for (int i = 0; i < context_numBits; i++) {
							context_data_val = (context_data_val << 1) | value;
							if (context_data_position == bitsPerChar - 1) {
								context_data_position = 0;
								context_data.append(getCharFromInt.doFunc(context_data_val));
								context_data_val = 0;
							} else {
								context_data_position++;
							}
							value = 0;
						}
						value = context_w.charAt(0);
						for (int i = 0; i < 16; i++) {
							context_data_val = (context_data_val << 1) | (value & 1);
							if (context_data_position == bitsPerChar - 1) {
								context_data_position = 0;
								context_data.append(getCharFromInt.doFunc(context_data_val));
								context_data_val = 0;
							} else {
								context_data_position++;
							}
							value = value >> 1;
						}
					}
					context_enlargeIn--;
					if (context_enlargeIn == 0) {
						context_enlargeIn = powerOf2(context_numBits);
						context_numBits++;
					}
					context_dictionaryToCreate.remove(context_w);
				} else {
					value = context_dictionary.get(context_w);
					for (int i = 0; i < context_numBits; i++) {
						context_data_val = (context_data_val << 1) | (value & 1);
						if (context_data_position == bitsPerChar - 1) {
							context_data_position = 0;
							context_data.append(getCharFromInt.doFunc(context_data_val));
							context_data_val = 0;
						} else {
							context_data_position++;
						}
						value = value >> 1;
					}

				}
				context_enlargeIn--;
				if (context_enlargeIn == 0) {
					context_enlargeIn = powerOf2(context_numBits);
					context_numBits++;
				}
				context_dictionary.put(context_wc, context_dictSize++);
				context_w = context_c;
			}
		}

		if (!context_w.isEmpty()) {
			if (context_dictionaryToCreate.contains(context_w)) {
				if (context_w.charAt(0) < 256) {
					for (int i = 0; i < context_numBits; i++) {
						context_data_val = (context_data_val << 1);
						if (context_data_position == bitsPerChar - 1) {
							context_data_position = 0;
							context_data.append(getCharFromInt.doFunc(context_data_val));
							context_data_val = 0;
						} else {
							context_data_position++;
						}
					}
					value = context_w.charAt(0);
					for (int i = 0; i < 8; i++) {
						context_data_val = (context_data_val << 1) | (value & 1);
						if (context_data_position == bitsPerChar - 1) {
							context_data_position = 0;
							context_data.append(getCharFromInt.doFunc(context_data_val));
							context_data_val = 0;
						} else {
							context_data_position++;
						}
						value = value >> 1;
					}
				} else {
					value = 1;
					for (int i = 0; i < context_numBits; i++) {
						context_data_val = (context_data_val << 1) | value;
						if (context_data_position == bitsPerChar - 1) {
							context_data_position = 0;
							context_data.append(getCharFromInt.doFunc(context_data_val));
							context_data_val = 0;
						} else {
							context_data_position++;
						}
						value = 0;
					}
					value = context_w.charAt(0);
					for (int i = 0; i < 16; i++) {
						context_data_val = (context_data_val << 1) | (value & 1);
						if (context_data_position == bitsPerChar - 1) {
							context_data_position = 0;
							context_data.append(getCharFromInt.doFunc(context_data_val));
							context_data_val = 0;
						} else {
							context_data_position++;
						}
						value = value >> 1;
					}
				}
				context_enlargeIn--;
				if (context_enlargeIn == 0) {
					context_enlargeIn = powerOf2(context_numBits);
					context_numBits++;
				}
				context_dictionaryToCreate.remove(context_w);
			} else {
				value = context_dictionary.get(context_w);
				for (int i = 0; i < context_numBits; i++) {
					context_data_val = (context_data_val << 1) | (value & 1);
					if (context_data_position == bitsPerChar - 1) {
						context_data_position = 0;
						context_data.append(getCharFromInt.doFunc(context_data_val));
						context_data_val = 0;
					} else {
						context_data_position++;
					}
					value = value >> 1;
				}

			}
			context_enlargeIn--;
			if (context_enlargeIn == 0) {
				context_numBits++;
			}
		}

		value = 2;
		for (int i = 0; i < context_numBits; i++) {
			context_data_val = (context_data_val << 1) | (value & 1);
			if (context_data_position == bitsPerChar - 1) {
				context_data_position = 0;
				context_data.append(getCharFromInt.doFunc(context_data_val));
				context_data_val = 0;
			} else {
				context_data_position++;
			}
			value = value >> 1;
		}

		while (true) {
			context_data_val = (context_data_val << 1);
			if (context_data_position == bitsPerChar - 1) {
				context_data.append(getCharFromInt.doFunc(context_data_val));
				break;
			} else
				context_data_position++;
		}
		return context_data.toString();
	}

	private abstract static interface DecompressFunctionWrapper {
		public abstract char doFunc(int i);
	}

	@Getter
	@Setter
	@NoArgsConstructor
	@AllArgsConstructor
	protected static class DecData {
		private char val;
		private int position;
		private int index;
	}

	public static String f(int i) {
		return String.valueOf((char) i);
	}

	public static char fc(int i) {
		return (char) i;
	}

	public static String decompress(final String compressed) {
		if (compressed == null) {
			return empty_string;
		}
		if (compressed.isEmpty()) {
			return null;
		}
		return LZString._decompress(compressed.length(), 32768, compressed::charAt);
	}

	private static String _decompress(int length, int resetValue, DecompressFunctionWrapper getNextValue) {
		List<String> dictionary = new ArrayList<>();

		String entry;
		StringBuilder result = new StringBuilder();
		String w;
		String c;
		int enlargeIn;
		int dictSize;
		int numBits;
		int bits;
		int resb;
		int maxpower;
		int power;
		int dsize;

		enlargeIn = 4;
		dictSize = 4;
		numBits = 3;
		bits = 0;

		DecData data = new DecData(getNextValue.doFunc(0), resetValue, 1);

		for (int i = 0; i < 3; i += 1) {
			dictionary.add(i, f(i));
		}

		maxpower = powerOf2(2);
		power = 1;
		while (power != maxpower) {
			resb = data.getVal() & data.getPosition();
			int pos = data.getPosition() >> 1;
			data.setPosition(pos);
			if (data.getPosition() == 0) {
				data.setPosition(resetValue);
				data.setVal(getNextValue.doFunc(data.getIndex()));
				data.setIndex(data.getIndex() + 1);
			}
			bits |= (resb > 0 ? 1 : 0) * power;
			power <<= 1;
		}

		c = f(bits);
		switch (bits) {
		case 0:
			bits = 0;
			maxpower = powerOf2(8);
			power = 1;
			while (power != maxpower) {
				resb = data.getVal() & data.getPosition();
				int pos = data.getPosition() >> 1;
				data.setPosition(pos);
				if (data.getPosition() == 0) {
					data.setPosition(resetValue);
					data.setVal(getNextValue.doFunc(data.getIndex()));
					data.setIndex(data.getIndex() + 1);
				}
				bits |= (resb > 0 ? 1 : 0) * power;
				power <<= 1;
			}
			c = f(bits);
			break;
		case 1:
			bits = 0;
			maxpower = powerOf2(16);
			power = 1;
			while (power != maxpower) {
				resb = data.getVal() & data.getPosition();
				int pos = data.getPosition() >> 1;
				data.setPosition(pos);
				if (data.getPosition() == 0) {
					data.setPosition(resetValue);
					data.setVal(getNextValue.doFunc(data.getIndex()));
					data.setIndex(data.getIndex() + 1);
				}
				bits |= (resb > 0 ? 1 : 0) * power;
				power <<= 1;
			}
			c = f(bits);
			break;
		case 2:
			return empty_string;
		}

		dictionary.add(3, c);
		w = c;
		result.append(w);

		while (true) {
			if (data.getIndex() > length) {
				return empty_string;
			}

			bits = 0;
			maxpower = powerOf2(numBits);
			power = 1;
			while (power != maxpower) {
				resb = data.getVal() & data.getPosition();
				int pos = data.getPosition() >> 1;
				data.setPosition(pos);
				if (data.getPosition() == 0) {
					data.setPosition(resetValue);
					data.setVal(getNextValue.doFunc(data.getIndex()));
					data.setIndex(data.getIndex() + 1);
				}
				bits |= (resb > 0 ? 1 : 0) * power;
				power <<= 1;
			}

			dsize = bits;

			switch (bits) {
			case 0:
				bits = 0;
				maxpower = powerOf2(8);
				power = 1;
				while (power != maxpower) {
					resb = data.getVal() & data.getPosition();
					int pos = data.getPosition() >> 1;
					data.setPosition(pos);
					if (data.getPosition() == 0) {
						data.setPosition(resetValue);
						data.setVal(getNextValue.doFunc(data.getIndex()));
						data.setIndex(data.getIndex() + 1);
					}
					bits |= (resb > 0 ? 1 : 0) * power;
					power <<= 1;
				}

				dictionary.add(dictSize++, f(bits));
				dsize = dictSize - 1;
				enlargeIn--;
				break;
			case 1:
				bits = 0;
				maxpower = powerOf2(16);
				power = 1;
				while (power != maxpower) {
					resb = data.getVal() & data.getPosition();
					int pos = data.getPosition() >> 1;
					data.setPosition(pos);
					if (data.getPosition() == 0) {
						data.setPosition(resetValue);
						data.setVal(getNextValue.doFunc(data.getIndex()));
						data.setIndex(data.getIndex() + 1);
					}
					bits |= (resb > 0 ? 1 : 0) * power;
					power <<= 1;
				}
				dictionary.add(dictSize++, f(bits));
				dsize = dictSize - 1;
				enlargeIn--;
				break;
			case 2:
				return result.toString();
			}

			if (enlargeIn == 0) {
				enlargeIn = powerOf2(numBits);
				numBits++;
			}

			if (dsize < dictionary.size() && dictionary.get(dsize) != null) {
				entry = dictionary.get(dsize);
			} else {
				if (dsize == dictSize) {
					entry = w + w.charAt(0);
				} else {
					return null;
				}
			}
			result.append(entry);
			dictionary.add(dictSize++, w + entry.charAt(0));
			enlargeIn--;
			w = entry;
			if (enlargeIn == 0) {
				enlargeIn = powerOf2(numBits);
				numBits++;
			}

		}

	}

	private static int powerOf2(int power) {
		return 1 << power;
	}

}