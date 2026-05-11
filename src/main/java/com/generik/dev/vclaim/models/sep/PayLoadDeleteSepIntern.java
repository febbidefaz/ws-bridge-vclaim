package com.generik.dev.vclaim.models.sep;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class PayLoadDeleteSepIntern {
	private String noSep;
	private String noSurat;
	private String tglRujukanInternal;
	private String kdPoliTuj;		
	private String user;
}
