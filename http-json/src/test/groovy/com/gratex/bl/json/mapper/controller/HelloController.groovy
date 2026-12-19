package com.gratex.bl.json.mapper.controller

import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RestController

/* POST http://localhost:8080/test
{
	"_id": "59ce044fd7f768528b867eaf",
	"str": "abc",
	"bool": true,
	"dt": "2017-09-29T10:29:03.683",
	"d": "2017-09-29",
	"intNum": 3,
	"longNum": 50,
	"decNum": 12.5,
	"lst": [ 1, 9 ],
	"ba": "aGVsbG8="
} */
@RestController
class HelloController {

    @PostMapping("/test")
    JacksonEntity test(@RequestBody JacksonEntity en){
        return en
    }

}
