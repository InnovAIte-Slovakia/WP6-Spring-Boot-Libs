package com.gratex.rqlAntlr.spring;

import com.gratex.rqlAntlr.Rql;
import com.gratex.rqlAntlr.xpath.Like;
import com.gratex.rqlAntlr.xpath.XRql;
import com.gratex.rqlAntlr.xpath.convert.UniformComarable;
import org.apache.commons.lang3.StringUtils;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurationSupport;

import java.text.Collator;
import java.time.LocalDateTime;
import java.util.List;

public class RqlWebMvcConfigurationSupport extends WebMvcConfigurationSupport implements RqlFactory{
	private static volatile RqlWebMvcConfigurationSupport support; 
	public static RqlWebMvcConfigurationSupport SUPPORT(){
		if(support == null) {
			support = new RqlWebMvcConfigurationSupport();
		}
		return support;
	}

  private static void SUPPORT(RqlWebMvcConfigurationSupport s){ support = s; }

	public RqlWebMvcConfigurationSupport(){ SUPPORT(this); }
	
	/* @Bean
	public RequestMappingHandlerMapping requestMappingHandlerMapping() {
		RqlMappingHandler handlerMapping = new RqlMappingHandler();
		handlerMapping.setRqlFactory(this);
		handlerMapping.setOrder(0);
		handlerMapping.setRemoveSemicolonContent(false);
		handlerMapping.setInterceptors(getInterceptors(null, null));
		handlerMapping.setContentNegotiationManager(mvcContentNegotiationManager());
		return handlerMapping;
	} */
	
	private RqlArgumentResolver rqlArgumentResolver = null;
	public RqlArgumentResolver getRqlArgumentResolver() {
		if(rqlArgumentResolver == null) {
			rqlArgumentResolver = new RqlArgumentResolver(this);
		}
		return rqlArgumentResolver; 
	}

	@Override
	protected void addArgumentResolvers(List<HandlerMethodArgumentResolver> argumentResolvers) {
		super.addArgumentResolvers(argumentResolvers);
		//rqlArgumentResolver = new RqlArgumentResolver(this);
		argumentResolvers.add(getRqlArgumentResolver());
//		argumentResolvers.add(new RequestArrumentResolver()); // rqlArgumentResolver
	}

	public Object rqlSerialize(Object o){
		return o;
	}
	
	@Override
	public Rql createRql(String s) {
		return new XRql(s);
	}
	
	public Collator getCollator(){
		// getLangService().getCurrentLang().getLocale()
		Collator coll = Collator.getInstance();
		coll.setStrength(Collator.PRIMARY);
		return coll;
	}
	
	public Object xConvert(Object o){
		return o;
	}
	
	public UniformComarable<?, ?> uniformComarable(Class<?> a, Class<?> b){
		return null;
	}
	
	public String actualTime(){
		return LocalDateTime.now().toString();
	}

	private LocalDateTime date(LocalDateTime ldt, final String p) {
		String rmd[] = p.split("\\/");

		if (!"_".equals(rmd[0])) {
			int tmp = Integer.parseInt(rmd[0]);

			if (rmd[0].startsWith("+") || rmd[0].startsWith("-")) {
				if (tmp > 0) {
					ldt = ldt.plusYears(tmp);
				} else if (tmp < 0) {
					ldt = ldt.minusYears(tmp * -1);
				}
			} else {
				ldt = ldt.withYear(tmp);
			}

		}

		if (!"_".equals(rmd[1])) {
			int tmp = Integer.parseInt(rmd[1]);

			if (rmd[1].startsWith("+") || rmd[1].startsWith("-")) {
				if (tmp > 0) {
					ldt = ldt.plusMonths(tmp);
				} else if (tmp < 0) {
					ldt = ldt.minusMonths(tmp * -1);
				}
			} else {
				ldt = ldt.withMonth(tmp);
			}

		}

		if (!"_".equals(rmd[2])) {
			int tmp = Integer.parseInt(rmd[2]);

			if (rmd[2].startsWith("+") || rmd[2].startsWith("-")) {
				if (tmp > 0) {
					ldt = ldt.plusDays(tmp);
				} else if (tmp < 0) {
					ldt = ldt.minusDays(tmp * -1);
				}
			} else {
				ldt = ldt.withDayOfMonth(tmp);
			}

		}
		return ldt;
	}

	private LocalDateTime timePart(LocalDateTime ldt, final String p) {
		String hms[] = p.split("\\:");

		if (!"_".equals(hms[0])) {
			int tmp = Integer.parseInt(hms[0]);

			if (hms[0].startsWith("+") || hms[0].startsWith("-")) {
				if (tmp > 0) {
					ldt = ldt.plusHours(tmp);
				} else if (tmp < 0) {
					ldt = ldt.minusHours(tmp * -1);
				}
			} else {
				ldt = ldt.withHour(tmp);
			}

		}

		if (!"_".equals(hms[1])) {
			int tmp = Integer.parseInt(hms[1]);

			if (hms[1].startsWith("+") || hms[1].startsWith("-")) {
				if (tmp > 0) {
					ldt = ldt.plusMinutes(tmp);
				} else if (tmp < 0) {
					ldt = ldt.minusMinutes(tmp * -1);
				}
			} else {
				ldt = ldt.withMinute(tmp);
			}

		}

		if (!"_".equals(hms[2])) {
			int tmp = Integer.parseInt(hms[2]);

			if (hms[2].startsWith("+") || hms[2].startsWith("-")) {
				if (tmp > 0) {
					ldt = ldt.plusSeconds(tmp);
				} else if (tmp < 0) {
					ldt = ldt.minusSeconds(tmp * -1);
				}
			} else {
				ldt = ldt.withSecond(tmp);
			}

		}

		return ldt;
	}

	private LocalDateTime milis(LocalDateTime ldt, final String p) {
		if (!"_".equals(p)) {
			int tmp = Integer.parseInt(p) * 1000000;

			if (p.startsWith("+") || p.startsWith("-")) {
				if (tmp > 0) {
					ldt = ldt.plusNanos(tmp);
				} else if (tmp < 0) {
					ldt = ldt.minusNanos(tmp * -1);
				}
			} else {
				ldt = ldt.withNano(tmp);
			}

		}

		return ldt;
	}

	private LocalDateTime time(LocalDateTime ldt, final String p) {
		String tm[] = p.split("\\.");
		if (tm.length == 2) {
			ldt = timePart(ldt, tm[0]);
			ldt = milis(ldt, tm[1]);
		} else {
			ldt = timePart(ldt, tm[0]);
		}
		return ldt;
	}

	/**
	 * @param p  _-_-_ 0:0:0.0
	 */
	public String asDate(String d, String p){
		boolean z = d.endsWith("Z");
		if (z) {
			d = d.substring(0, d.length() - 1);
		}

		LocalDateTime ldt = LocalDateTime.parse(d); //read as LocalDateTime

		//_-_-_ 0:0:0.0
		String s_dt[] = p.split(" ");
		if (s_dt.length == 2) {
			ldt = date(ldt, s_dt[0]);
			ldt = time(ldt, s_dt[1]);
		} else if (s_dt[0].contains("/")) {
			ldt = date(ldt, s_dt[0]);
			String tmp = ldt.toString();
			int i = tmp.indexOf("T");
			return tmp.substring(0, i);
		} else if (s_dt[0].contains(":")) {
			ldt = time(ldt, s_dt[0]);
			String tmp = ldt.toString();
			int i = tmp.indexOf("T");
			return tmp.substring(i + 1);
		} else {
			throw new RuntimeException("unsupported format " + p);
		}

		return ldt.toString(); // db
	}
	
	public String rewrite(String name) {
		return null;
	}

	private static volatile RqlTransactionSupport rqlTransactionSupport;

	public static void setSupport(RqlTransactionSupport support) {
		rqlTransactionSupport = support;
	}

	public String currentUser(String tpe) {
		return rqlTransactionSupport.currentUser(tpe);
	}
	
	/** datumy currency, ... 
	 * @see com.gratex.rqlAntlr.builder.JavaRql
	 * ak to nekonvertnem tak nebude fungovat prilis vela veci alebo doplnim prilis vela if-ov */
	public String rqlValue(Object v){
		if(v == null) {
			return "";
		}
		return v.toString();
	}

	public void onXLike(Like like){}

	/** http://commons.apache.org/proper/commons-lang/apidocs/org/apache/commons/lang3/StringUtils.html */
	public boolean fuzzySearch(String a, String b){
		return StringUtils.getJaroWinklerDistance(a, b) >= 0.8d;
	}

}
