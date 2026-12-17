// PROYECTO → fichero nuevo: src/main/java/JAXBTest.java
import java.io.File;
import java.math.BigDecimal;
import java.math.BigInteger;

import javax.xml.namespace.QName;

import frutas.*;

import jakarta.xml.bind.*;

import javax.xml.XMLConstants;
import javax.xml.validation.Schema;
import javax.xml.validation.SchemaFactory;

import org.xml.sax.SAXException;


public class JAXBTest {

    private static final String CONTEXT_PATH = "frutas";
    private static final String XML_FILE = "datos/pallet.xml";
    private static final String XML_SALIDA = "datos/pallet_modificado.xml";

    // PROYECTO → añadir debajo de la constante XML_SALIDA
    private static final String XSD_FILE = "src/main/xsd/frutas.xsd";

    public static void main(String[] args) {
        try {
            // Crear contexto y crear unmarshaller
            JAXBContext context = JAXBContext.newInstance(CONTEXT_PATH);
            Unmarshaller unmarshaller = context.createUnmarshaller();

            // PROYECTO → añadir después de crear el unmarshaller
            // Validar contra el esquema al leer: si el XML no cumple el XSD, unmarshal lanza una excepción
            SchemaFactory schemaFactory = SchemaFactory.newInstance(XMLConstants.W3C_XML_SCHEMA_NS_URI);
            Schema schema = schemaFactory.newSchema(new File(XSD_FILE));
            unmarshaller.setSchema(schema);

            // Unmarshal XML a objetos Java
            JAXBElement<Pallet> jaxbElement = (JAXBElement<Pallet>) unmarshaller.unmarshal(new File(XML_FILE)); // Unmarshal a JAXBElement
            Pallet pallet = jaxbElement.getValue();  // Obtener el objeto Pallet desenvuelto
            System.out.println("Unmarshal realizado exitosamente.");

            // Mostrar el contenido inicial
            mostrarPallet(pallet);

            // PROYECTO → añadir al final del try del main de JAXBTest
            // Añadir una nueva Caja
            Caja nuevaCaja = new Caja();
            nuevaCaja.setId("Caja003");
            nuevaCaja.setPeso(new BigDecimal("75.0"));
            nuevaCaja.setMaterial("Madera");
            nuevaCaja.setColor("Natural");

            // Añadir frutas a la nueva caja
            Fruta nuevaFruta1 = new Fruta();
            nuevaFruta1.setNombre("Naranja");
            nuevaFruta1.setCantidad(BigInteger.valueOf(100));
            nuevaFruta1.setPeso(new BigDecimal("0.2"));
            nuevaFruta1.setMadurez("Alta");
            nuevaFruta1.setOrigen("México");

            Fruta nuevaFruta2 = new Fruta();
            nuevaFruta2.setNombre("Limón");
            nuevaFruta2.setCantidad(BigInteger.valueOf(150));
            nuevaFruta2.setPeso(new BigDecimal("0.15"));
            nuevaFruta2.setMadurez("Media");
            nuevaFruta2.setOrigen("España");

            nuevaCaja.getFruta().add(nuevaFruta1);
            nuevaCaja.getFruta().add(nuevaFruta2);

            pallet.getCaja().add(nuevaCaja);
            System.out.println("\nAñadida nueva Caja.");

            // Borrar una Caja existente por ID
            String idCajaABorrar = "Caja001";
            Caja cajaABorrar = null;
            for (Caja caja : pallet.getCaja()) {
                if (caja.getId().equals(idCajaABorrar)) {
                    cajaABorrar = caja;
                    break;
                }
            }
            if (cajaABorrar != null) {
                pallet.getCaja().remove(cajaABorrar);
                System.out.println("Caja con ID " + idCajaABorrar + " borrada.");
            } else {
                System.out.println("Caja con ID " + idCajaABorrar + " no encontrada.");
            }

            // Consultar una Fruta específica
            String nombreFrutaConsultar = "Banana";
            for (Caja caja : pallet.getCaja()) {
                for (Fruta fruta : caja.getFruta()) {
                    if (fruta.getNombre().equalsIgnoreCase(nombreFrutaConsultar)) {
                        System.out.println("\nFruta encontrada: " + fruta.getNombre() +
                                ", Cantidad: " + fruta.getCantidad() +
                                ", Origen: " + fruta.getOrigen());
                    }
                }
            }

            // Modificar el destino del Pallet
            pallet.setDestino("Almacén Norte");
            System.out.println("\nDestino del Pallet modificado a: " + pallet.getDestino());

            // PROYECTO → añadir al final del try del main de JAXBTest
            // Marshalizar el objeto Pallet de vuelta a XML usando JAXBElement
            Marshaller marshaller = context.createMarshaller();
            marshaller.setProperty(Marshaller.JAXB_FORMATTED_OUTPUT, Boolean.TRUE);

            // PROYECTO → añadir después de setProperty del marshaller
            marshaller.setSchema(schema); // no escribe un XML que no cumpla el esquema

            JAXBElement<Pallet> rootElement = new JAXBElement<>(new QName("http://example.com/frutas", "Pallet"), Pallet.class, pallet);
            marshaller.marshal(rootElement, new File(XML_SALIDA));
            System.out.println("\nMarshal realizado exitosamente. Archivo '" + XML_SALIDA + "' generado.");


        } catch (JAXBException e) {
            e.printStackTrace();
        }
        // PROYECTO → añadir después del catch de JAXBException
        catch (SAXException e) {
            System.out.println("El esquema " + XSD_FILE + " tiene errores: " + e.getMessage());
        }
    }

    private static void mostrarPallet(Pallet pallet) {
        System.out.println("Detalles del Pallet:");
        System.out.println("ID: " + pallet.getId());
        System.out.println("Peso Total: " + pallet.getPesoTotal());
        System.out.println("Destino: " + pallet.getDestino());
        System.out.println("Fecha de Envío: " + pallet.getFechaEnvio());

        for (Caja caja : pallet.getCaja()) {
            System.out.println("\n  Caja ID: " + caja.getId());
            System.out.println("  Peso: " + caja.getPeso());
            System.out.println("  Material: " + caja.getMaterial());
            System.out.println("  Color: " + caja.getColor());

            for (Fruta fruta : caja.getFruta()) {
                System.out.println("    Fruta: " + fruta.getNombre());
                System.out.println("      Cantidad: " + fruta.getCantidad());
                System.out.println("      Peso: " + fruta.getPeso());
                System.out.println("      Madurez: " + fruta.getMadurez());
                System.out.println("      Origen: " + fruta.getOrigen());
            }
        }
    }
}