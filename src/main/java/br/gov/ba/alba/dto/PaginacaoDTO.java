package br.gov.ba.alba.dto;

import java.io.Serializable;

public class PaginacaoDTO implements Serializable {
	
	private Integer total_registros;
	
	private Integer pagina_atual;
	
	private Integer ultima_pagina;
	
	private Integer registros_pagina;

	public Integer getTotal_registros() {
		return total_registros;
	}

	public void setTotal_registros(Integer total_registros) {
		this.total_registros = total_registros;
	}

	public Integer getPagina_atual() {
		return pagina_atual;
	}

	public void setPagina_atual(Integer pagina_atual) {
		this.pagina_atual = pagina_atual;
	}

	public Integer getUltima_pagina() {
		return ultima_pagina;
	}

	public void setUltima_pagina(Integer ultima_pagina) {
		this.ultima_pagina = ultima_pagina;
	}

	public Integer getRegistros_pagina() {
		return registros_pagina;
	}

	public void setRegistros_pagina(Integer registros_pagina) {
		this.registros_pagina = registros_pagina;
	}
	
}
