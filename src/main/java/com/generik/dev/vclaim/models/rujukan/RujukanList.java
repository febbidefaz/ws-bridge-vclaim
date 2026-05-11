package com.generik.dev.vclaim.models.rujukan;


import java.util.List;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class RujukanList {	
	private String asalFaskes;
	private List<Rujuk> rujukan;
}
