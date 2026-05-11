package com.generik.dev.vclaim.models.rujukfrom;


import java.util.List;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class AsalRujukanList {	
	private String asalFaskes;
	private List<NoRujuk> rujukan;
}
