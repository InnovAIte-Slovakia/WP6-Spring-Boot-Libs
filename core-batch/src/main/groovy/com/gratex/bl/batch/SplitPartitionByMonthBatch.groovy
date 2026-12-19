package com.gratex.bl.batch


import groovy.transform.CompileStatic
import org.springframework.beans.factory.InitializingBean
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Component

import javax.sql.DataSource
import java.time.LocalDate
import java.time.YearMonth

@Component
@CompileStatic
class SplitPartitionByMonthBatch extends BatchProcessor implements InitializingBean {

	@Value('${splitPartitionByMonthBatch.enabled:false}')
    private boolean enabled

	@Override
	void afterPropertiesSet() throws Exception {
		//runs every month
		if(enabled) {
			cronService.add(beanName, "0 0 1 * * ?", this)
		}

		//execute(null)
	}

	@Autowired(required = false)
	DataSource ds

	boolean createNext(int rok, int month){
		LocalDate n = LocalDate.now().plusYears(100)
		if(rok < n.getYear()) return true
		if(rok == n.getYear() && month < n.getMonthValue() ) return true
		return false
	}

	@Override
	void execute(Map context) {


		ds.getConnection().withCloseable { c ->

			def commands = new ArrayList<String>()

			c.prepareStatement('''
				select f.name,  max(r.value) as split
					from sys.partition_range_values r 
						join sys.partition_functions f on r.function_id = f.function_id
					group by f.name
				''').withCloseable { ps ->

				ps.executeQuery().withCloseable { rs ->
					while (rs.next()){
						def fNm = rs.getString(1)
						def maxValue = rs.getString(2)

						if(maxValue.matches('[0-9]{6}')){ // 202302
							def year = Integer.parseInt( maxValue.substring(0, 4) )
							def month = Integer.parseInt( maxValue.substring(4, 6) )
							if(createNext(year, month)){
								def ym = YearMonth.of(year, month).plusMonths(1)

								def n = ''+ym.getYear()
								if(ym.getMonth().value <= 9) n += '0'
								n += ''+ym.getMonth().value

								commands.add(""" ALTER PARTITION FUNCTION $fNm() SPLIT RANGE ('$n') """.toString())
							}
						}else if(maxValue.matches('[0-9]{4}-[0-9]{2}-[0-9]{2} 00\\:00\\:00\\.000')){ // 2021-07-01 00:00:00.000
							def year = Integer.parseInt( maxValue.substring(0, 4) )
							def month = Integer.parseInt( maxValue.substring(5, 7) )
							if(createNext(year, month)){
								def ym = YearMonth.of(year, month).plusMonths(1)

								def n = ''+ym.getYear()+'-'
								if(ym.getMonth().value <= 9) n += '0'
								n += ''+ym.getMonth().value
								n += maxValue.substring(7)

								commands.add(""" ALTER PARTITION FUNCTION $fNm() SPLIT RANGE ('$n') """.toString())
							}
						}

					}
				}
			}

			for(cmd in commands){
				c.prepareStatement(cmd).withCloseable { ps ->
					ps.executeUpdate()
				}
			}

		}
	}
}
