/**
 * Zeigt eine Fehlermeldung mit dem gemeinsamen Fehlerstil innerhalb eines sicheren Bildschirmbereichs.
 */
import { Text } from "react-native";
import { globalStyles } from "@/styles/globalStyle";
import { SafeAreaView } from "react-native-safe-area-context";


interface ErrorViewProps {
  message: string;
}

const ErrorView = ({ message }: ErrorViewProps) => {
  return (
     <SafeAreaView style={globalStyles.container}>
  
       <Text style={globalStyles.error}>{message}</Text>

    </SafeAreaView>
    );
};

export default ErrorView;
