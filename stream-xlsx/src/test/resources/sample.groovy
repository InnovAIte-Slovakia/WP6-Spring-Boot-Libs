import com.gratex.bl.xlsx.ISheet
import com.gratex.bl.xlsx.StreamXlsx

InputStream template = null
OutputStream out = null

new StreamXlsx(template).withCloseable { StreamXlsx s ->
    ISheet sh = s.sheet(0, ['a':1])

    3.times {
        sh.add('item', ['b': it])
    }

    s.write(out)
}