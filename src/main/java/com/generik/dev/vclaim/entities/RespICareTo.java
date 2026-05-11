package com.generik.dev.vclaim.entities;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Table(value = "RESPONSEICARE")
@Getter
@Setter
@NoArgsConstructor
public class RespICareTo {
	@Id
    private Long id ;       
	private String url;

}
