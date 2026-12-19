package com.gratex.bl.dms.multipart
/*

@CompileStatic
class MultipartRequestUtil {

    @Autowired
    MappingJackson2HttpMessageConverter converter

    Object apply(MultipartHttpServletRequest request, Function<MultipartRequest, Object> fn){
        new MultipartRequest(request).withCloseable { r ->
            r.parse()
            def ret = fn.apply(r)

            if ("iframe".equals(request.getParameter("uploadType"))) {
                if(ret != null){
                    return "<textarea>"+ converter.objectMapper.writeValueAsString(ret) +"</textarea>"
                }else{
                    return "<textarea></textarea>"
                }
            }

            return ret
        }
    }

}
*/
